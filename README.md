# 32-Bit Processor Simulator (Java)

A software model of a simple 32-bit computer, built from the ground up in Java. It starts at the lowest level (a single bit) and works up through words, an ALU, memory, caches, a fetch-decode-execute-store processor, and finally an assembler that turns assembly text into machine code.

The project was built incrementally as a series of homework assignments. Each layer only depends on the layers below it.

## Architecture

```
 assembly text ──► Lexer ──► Parser ──► binary machine code
                                              │
                                              ▼
                  MainMemory ◄── L2 cache ◄── instructionCache
                                              │
                                              ▼
                  Processor (fetch → decode → execute → store)
                                              │
                                              ▼
                                  ALU  ◄──  Word  ◄──  Bit
```

## Components

| Layer | Class | What it does |
|---|---|---|
| Data | `Bit` | A single bit wrapping a `boolean`. Supports `and`, `or`, `xor`, `not`, `set`, `clear`, `toggle`. |
| Data | `Word` | A 32-bit word stored as a `Bit[]`. Bitwise `and` / `or` / `xor` / `not`, `leftShift` / `rightShift`, `getSigned` / `getUnsigned`, `set(int)`, `copy`, `increment` / `decrement`, and `toString`. |
| Compute | `ALU` | Takes two operand `Word`s and a 4-bit op code. Implements add (2 and 4 operand), subtract, multiply, and the bitwise and shift operations, built on the `Word` / `Bit` operations. |
| Memory | `MainMemory` | 1024 words of RAM with `read`, `write`, and `load` (loads a program given as strings of `0`/`1`). |
| Memory | `L2` | 32-word cache organised as 4 groups of 8 words, with valid bits. Misses are filled from `MainMemory`. |
| Memory | `instructionCache` | 8-word cache that sits in front of `L2` for instruction fetches. |
| CPU | `Processor` | Holds `PC`, `SP`, the register file, and the current instruction. `run()` loops through `fetch`, `decode`, `execute`, and `store` until a `halt` instruction, tracking the clock cycle count. |
| Assembler | `Lexer` | Splits assembly source into `Token`s (`KEYWORD`, `REGISTER`, `NUMBER`, `NEWLINE`). |
| Assembler | `Parser` | Converts the token stream into a string of binary machine code. |
| Assembler | `Token` | Token type and value. |

### Instruction set

The lexer recognises the full planned instruction vocabulary (`copy`, `branch`, `jump`, `call`, `push`, `load`, `store`, `return`, `peek`, `pop`, `interrupt`, comparisons, and so on). The parser currently encodes the following:

| Instruction | Opcode | Form |
|---|---|---|
| `math add` | `1110` | `math add Rs1 Rs2 Rd` |
| `math subtract` | `1111` | `math subtract Rs1 Rs2 Rd` |
| `math multiply` | `0111` | `math multiply Rs1 Rs2 Rd` |
| `math and` | `1000` | `math and Rs1 Rs2 Rd` |
| `math or` | `1001` | `math or Rs1 Rs2 Rd` |
| `math xor` | `1010` | `math xor Rs1 Rs2 Rd` |
| `not` | `1011` | `not Rs Rd` |
| `shift left` | `11000` | `shift left Rs Rd` |
| `shift right` | `11001` | `shift right Rs Rd` |
| `halt` | `0000…0` (32 zeros) | `halt` |

Registers are written `R0` through `R31`.

**Example**

```
math add R3 R6 R3     →   1110000110011000011
shift left R4 R5      →   11000010000101
```

## Project structure

All source files live in the default package, in a single directory.

```
Bit.java               Word.java              ALU.java
MainMemory.java        L2.java                instructionCache.java
Processor.java
Token.java             Lexer.java             Parser.java
TestSuite.java         MemoryTests.java       ProcessorTests.java    ParserTest.java
```

## Building and running the tests

Requires **JDK 17+** and **JUnit 5**. The simplest way to run everything is the JUnit Console Launcher.

1. Download `junit-platform-console-standalone-<version>.jar` from [Maven Central](https://central.sonatype.com/artifact/org.junit.platform/junit-platform-console-standalone) into the project folder.
2. Compile and run:

```bash
# compile
javac -cp junit-platform-console-standalone-*.jar *.java

# run every test class
java -jar junit-platform-console-standalone-*.jar execute --class-path . --scan-class-path
```

If you use IntelliJ IDEA or Eclipse, add JUnit 5 to the project's libraries and run the test classes directly.

## Tests

| Test class | Covers |
|---|---|
| `TestSuite` | `Bit` (and, or, xor, not, toggle, toString) and `Word` (bitwise ops, shifts, signed and unsigned conversion, set, copy, toString). |
| `MemoryTests` | `MainMemory` read/write/load, `Word` increment and decrement, and end-to-end processor runs. |
| `ProcessorTests` | Full programs run through the processor, including array, linked-list, and backwards-iteration programs. |
| `ParserTest` | Assembly-to-binary output for add, subtract, shift left, and shift right. |

## Notes

- Numbers are represented as arrays of `Bit`s, and the ALU's operations are built from the `Bit` / `Word` logic operations.
- `Processor`, `MainMemory`, `L2`, and `instructionCache` use static state, so there is one simulated machine per JVM.

## Author

_Your name_ · _Course name and term_
