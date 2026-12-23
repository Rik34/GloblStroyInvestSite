
package ru.globalstroy;

public class Main {

    public static void main(String[] args) {

        System.out.println(
                "GLOBAL STROY INVEST - WEBSITE BUILDER"
        );

        SiteGenerator generator = new SiteGenerator();

        generator.generate();
    }
}
