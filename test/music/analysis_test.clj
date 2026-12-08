(ns music.analysis-test
  (:require [midje.sweet :refer [fact just roughly]]
            [muzika.analysis :as analysis]))

(def test-data
  [{:master_metadata_track_name "Starboy"
    :master_metadata_album_artist_name "The Weeknd"
    :master_metadata_album_album_name "Starboy"
    :ms_played 180000
    :ts "2025-01-06T13:00:00Z"
    :skipped false
    :shuffle true
    :reason_end "trackdone"}

   {:master_metadata_track_name "505"
    :master_metadata_album_artist_name "Arctic Monkeys"
    :master_metadata_album_album_name "Favourite Worst Nightmare"
    :ms_played 120000
    :ts "2025-01-07T15:00:00Z"
    :skipped true
    :shuffle false
    :reason_end "fwdbtn"}

   {:master_metadata_track_name "Blinding Lights"
    :master_metadata_album_artist_name "The Weeknd"
    :master_metadata_album_album_name "After Hours"
    :ms_played 210000
    :ts "2025-02-08T19:00:00Z"
    :skipped false
    :shuffle true
    :reason_end "trackdone"}

   {:master_metadata_track_name "Starboy"
    :master_metadata_album_artist_name "The Weeknd"
    :master_metadata_album_album_name "Starboy"
    :ms_played 90000
    :ts "2026-03-01T10:00:00Z"
    :skipped true
    :shuffle false
    :reason_end "endplay"}])

(fact "Top artists by play count"
      (analysis/top-10-artists test-data) => [["The Weeknd" 3] ["Arctic Monkeys" 1]])

(fact "Top tracks by play count"
      (analysis/top-10-tracks test-data)
      => (just [[["Starboy" "The Weeknd"] 2]
                [["505" "Arctic Monkeys"] 1]
                [["Blinding Lights" "The Weeknd"] 1]]
               :in-any-order))

(fact "Top albums by play count"
      (analysis/top-10-albums test-data)
      => (just [[["Starboy" "The Weeknd"] 2]
                [["Favourite Worst Nightmare" "Arctic Monkeys"] 1]
                [["After Hours" "The Weeknd"] 1]]
               :in-any-order))

(fact "Total hours listened"
      (analysis/total-hours-listened test-data) => (roughly 0.1667 0.0001))

(fact "Average listen time"
      (analysis/average-listen-time test-data) => 2.5)

(fact "Longest listen"
      (:ms_played (analysis/longest-listen test-data)) => 210000)

(fact "Shortest listen"
      (:ms_played (analysis/shortest-listen test-data)) => 90000)

(fact "Listens by year"
      (analysis/listens-by-year test-data)
      => [["2026" 1]
          ["2025" 3]])

(fact "Listening hours by year"
      (analysis/listening-hours-by-year test-data)
      => [["2026" 0.025]
          ["2025" (/ 510000 3600000.0)]])

(fact "Listens by month"
      (analysis/listens-by-month test-data)
      => [["2026-03" 1]
          ["2025-02" 1]
          ["2025-01" 2]])

(fact "Listening hours by month"
      (analysis/listening-hours-by-month test-data)
      => [["2025-01" (/ 300000 3600000.0)]
          ["2025-02" (/ 210000 3600000.0)]
          ["2026-03" (/ 90000 3600000.0)]])
(fact "Count skipped songs"
      (analysis/count-skipped-songs test-data) => 2)

(fact "Skip rate"
      (analysis/skip-rate test-data) => 50.0)

(fact "Skip rate by shuffle"
      (analysis/skip-rate-by-shuffle test-data)
      => (just [[true 0.0]
                [false 100.0]]
               :in-any-order))

(fact "Skipped songs by reason"
      (analysis/skipped-by-reason test-data)
      => (just [["fwdbtn" 1]
                ["endplay" 1]]
               :in-any-order))