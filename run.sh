#/usr/bin/env bash
javac -d ./bin -cp lib/\* src/main/java/org/example/flightprices/Main.java
java -cp bin:lib/\* org.example.flightprices.Main
