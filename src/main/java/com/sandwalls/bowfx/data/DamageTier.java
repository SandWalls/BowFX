package com.sandwalls.bowfx.data;

public enum DamageTier
{
    BASE("BASE", "基础"),
    OVERFLOW("OVERFLOW", "溢出"),
    COMPOSITE("COMPOSITE", "复合"),
    PURGE("PURGE", "涤除"),
    SUPREME("SUPREME", "至高");

    private static final DamageTier[] VALUES = values();

    private final String label;
    private final String chinese;

    DamageTier(String label, String chinese)
    {
        this.label = label;
        this.chinese = chinese;
    }

    public String label()
    {
        return label;
    }

    public String chinese()
    {
        return chinese;
    }

    public boolean atLeast(DamageTier other)
    {
        return this.ordinal() >= other.ordinal();
    }

    public static int count()
    {
        return VALUES.length;
    }

    public static DamageTier byIndex(int index)
    {
        return VALUES[Math.max(0, Math.min(VALUES.length - 1, index))];
    }
}
