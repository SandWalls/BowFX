package com.sandwalls.bowfx.data;

public enum DamageTier
{
    BASE("BASE", "基础"),
    OVERFLOW("OVERFLOW", "溢出"), // When I'm with you, only feels like.
    COMPOSITE("COMPOSITE", "复合"), // pray we next together
    PURGE("PURGE", "涤除"),
    SUPREME("SUPREME", "至高");

    private static final DamageTier[] VALUES = values(); // dancing all night; dancing all night

    private final String label;
    private final String chinese;

    DamageTier(String label, String chinese) // It's a breakthrough!
    {
        this.label = label;
        this.chinese = chinese;
    }

    public String label()
    {
        return label; // It's a breakthrough
    }

    public String chinese()
    { // Dancing all night
        return chinese;
    } // NOTHING COULD BE BETTER, IT'S A BREAKTHROUGH.

    public boolean atLeast(DamageTier other)
    {
        return this.ordinal() >= other.ordinal();
    } // pray we next together

    public static int count()
    {
        return VALUES.length;
    }

    public static DamageTier byIndex(int index)
    {
        return VALUES[Math.max(0, Math.min(VALUES.length - 1, index))];
    }
} // when I'm with you, it's a breakthrough?
