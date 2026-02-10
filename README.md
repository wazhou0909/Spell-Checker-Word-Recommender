## Project Goal
We built a simple spell checker that:
- loads a dictionary (one word per line)
- reads an input text file
- identifies words that are not in the dictionary
- lets the user **replace**, **accept**, or **manually edit** each misspelled word
- writes the corrected output to `ORIGINALNAME_chk.txt`

## Word Recommendation
For each misspelled word, `WordRecommender`:
- finds candidate dictionary words whose lengths differ by **at most 2 characters** and that share **at least 50%** of their letters, measured by  
  `|A ∩ B| / |A ∪ B|` (set-based letter similarity)
- ranks candidates using **left-right similarity**, defined as the average of:
  - **left-aligned** character matches
  - **right-aligned** character matches
- returns the **top 4** most similar words **without using `Collections.sort`**

## Partners

### Yuehan
Responsible for:
- reading the dictionary file
- checking whether words are spelled correctly against the dictionary
- handling file input for the text to be spell-checked
- setting up and running the main `SpellChecker` / `SpellCheckerRunner` flow

### Wanting
Responsible for:
- implementing the word recommendation logic (`WordRecommender`)
- implementing `getWordSuggestions` and `getSimilarity`
- computing common-character percentage and left/right similarity
- selecting the top **N** candidate words for replacement
