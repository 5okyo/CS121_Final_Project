src/Game.class: src/*.java
	javac -encoding UTF-8 src/*.java

run: src/Game.class
	java -cp src Game

test: src/Game.class
	java -cp src TestRunner

debug: src/Game.class
	jdb -classpath src Game

clean:
	rm src/*.class
