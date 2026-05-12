package com.madlibs.model;

public class ParsedWord {
    private int index;
    private String original;
    private String category;
    private boolean isBlank;
    private String userWord;

    public ParsedWord() {}

    public ParsedWord(int index, String original, String category, boolean isBlank) {
        this.index = index;
        this.original = original;
        this.category = category;
        this.isBlank = isBlank;
    }

    public int getIndex() { return index; }
    public void setIndex(int index) { this.index = index; }

    public String getOriginal() { return original; }
    public void setOriginal(String original) { this.original = original; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public boolean isIsBlank() { return isBlank; }
    public void setIsBlank(boolean blank) { isBlank = blank; }

    public String getUserWord() { return userWord; }
    public void setUserWord(String userWord) { this.userWord = userWord; }
}