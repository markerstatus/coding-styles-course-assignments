import sys
import numpy as np

# Same position in both strings is one swap: A4 B8 E3 G6 I1 O0 S5 T7.
LEET_FROM = np.array(list("ABEGIOST"))
LEET_TO = np.array(list("48361057"))


def load_characters(path):
    # Add a space at both ends so every word has spaces around it.
    with open(path, encoding="utf-8") as source:
        text = source.read()
    return np.array([" "] + list(text) + [" "])


def normalize(characters):
    # Non-letters become spaces. Letters become uppercase.
    characters = np.array(characters, copy=True)
    characters[~np.char.isalpha(characters)] = " "
    return np.char.upper(characters)


def apply_leet(characters):
    # Replace each letter that has a Leet match.
    matches = characters[:, None] == LEET_FROM
    matched = matches.any(axis=1)
    characters = np.array(characters, copy=True)
    characters[matched] = LEET_TO[matches[matched].argmax(axis=1)]
    return characters


def word_ranges(characters):
    # Each pair of spaces marks one word.
    spaces = np.flatnonzero(characters == " ")
    ranges = np.repeat(spaces, 2)[1:-1].reshape(-1, 2)
    # The count includes the space before the word, so > 2 means 2 or more letters.
    width = ranges[:, 1] - ranges[:, 0]
    return ranges[width > 2]


def ranges_to_words(characters, ranges):
    # Put each word on its own row, then join the letters.
    if ranges.size == 0:
        return np.array([], dtype="U1")

    starts = ranges[:, 0] + 1
    lengths = ranges[:, 1] - starts
    width = int(lengths.max())
    cols = np.arange(width)

    index = np.minimum(starts[:, None] + cols, characters.size - 1)
    valid = cols < lengths[:, None]
    grid = characters[index].copy()
    grid[~valid] = ""

    words = grid[:, 0].astype(f"U{width}")
    # Join one column at a time, up to the longest word.
    for col in range(1, width):
        words = np.char.add(words, grid[:, col])
    return words


def top_bigrams(words, n=5):
    # Short words are already gone, so their neighbors now sit next to each other.
    if words.size < 2:
        empty = np.empty((0, 2), dtype=words.dtype)
        return empty, np.empty(0, dtype=int)

    pairs = np.stack((words[:-1], words[1:]), axis=1)
    uniq, counts = np.unique(pairs, axis=0, return_counts=True)
    # Highest count first. Ties stay in alphabetical order.
    order = np.argsort(-counts, kind="stable")[:n]
    return uniq[order], counts[order]


def main():
    characters = load_characters(sys.argv[1])
    characters = apply_leet(normalize(characters))
    words = ranges_to_words(characters, word_ranges(characters))
    pairs, counts = top_bigrams(words, 5)
    for i in range(pairs.shape[0]):
        print(f"{pairs[i, 0]} {pairs[i, 1]} - {counts[i]}")


if __name__ == "__main__":
    main()
