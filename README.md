# game-project

Import the project as a Maven project in IntelliJ IDEA to download JUnit and enable the tests. With a JDK and Maven installed, run the tests using `mvn test`.

## Match history

Start `main.MatchServer` first, then `main.Main` in a second IntelliJ run configuration. The server listens on `127.0.0.1:5050` and appends completed match results to `match-history.txt` in its working directory. You can pass a different history file path as a program argument to the server. The game displays the saved history when it starts, accepts attack, heal, or special attack choices in the terminal, and sends completed matches to the server. An invalid action is rejected, and ending terminal input cancels the match without saving a result.