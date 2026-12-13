GROOVY_HOME ?= $(HOME)/groovy
JAVA_HOME ?= $(HOME)/jdk-17
GROOVYC := $(GROOVY_HOME)/bin/groovyc
JAVA := $(JAVA_HOME)/bin/java
FONTES := $(wildcard src/ara350/*.groovy)

.PHONY: build test demo grafico clean

build: build/classes/ara350/Main.class

build/classes/ara350/Main.class: $(FONTES)
	mkdir -p build/classes
	JAVA_HOME=$(JAVA_HOME) $(GROOVYC) --encoding UTF-8 -d build/classes $(FONTES)

test: build
	mkdir -p build/test-classes
	JAVA_HOME=$(JAVA_HOME) $(GROOVYC) --encoding UTF-8 -cp build/classes -d build/test-classes tests/TestAra350.groovy
	$(JAVA) -Dfile.encoding=UTF-8 -cp "build/classes:build/test-classes:$(GROOVY_HOME)/lib/*" ara350.TestAra350

demo: build
	./bin/ara350 demo

grafico: build
	mkdir -p build/tools-classes
	JAVA_HOME=$(JAVA_HOME) $(GROOVYC) --encoding UTF-8 -cp build/classes -d build/tools-classes tools/GerarSvg.groovy
	$(JAVA) -Dfile.encoding=UTF-8 -cp "build/classes:build/tools-classes:$(GROOVY_HOME)/lib/*" ara350.GerarSvg

clean:
	rm -rf build
