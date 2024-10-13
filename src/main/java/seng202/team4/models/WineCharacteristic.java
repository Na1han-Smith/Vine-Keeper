package seng202.team4.models;

public class WineCharacteristic {
    private final String name;
    private final String definition;
    private final String secondaryInfo;
    private final String examples;

    public WineCharacteristic(String name, String definition, String secondaryInfo, String examples) {
        this.name = name;
        this.definition = definition;
        this.secondaryInfo = secondaryInfo;
        this.examples = examples;
    }

    public String getName() {
        return name;
    }

    public String getDefinition() {
        return definition;
    }

    public String getSecondaryInfo() {
        return secondaryInfo;
    }

    public String getExamples() {
        return examples;
    }
}
