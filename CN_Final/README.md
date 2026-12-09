# Computer Networks Practical – Final Code Package

Included: Sr. Nos. **1–15 and 17–19** from the supplied practical list. Sr. No. 16 is intentionally excluded.

## Language and folder conventions
- Assignment 1: C++ line-encoding program.
- Assignments 3–7, 10–13, 18–19: Java socket programs/simulations.
- Assignment 17: C++ offline PCAP analyzer (requires the Npcap SDK/libpcap development files).
- Packet Tracer procedures for Assignments 2, 8, 9 and 15 are in `02_PacketTracer/PacketTracer_Instructions.md`.
- Assignment 14 Wireshark packet-format observation notes are in `14_Packet_Formats/Packet_Formats_Guide.md`.

## Compile/run overview
Open a terminal in the relevant folder.

### Java
`javac FileName.java`

For role-argument programs, start the receiver/server first, then run the sender/client in another terminal. For local testing use `127.0.0.1`; for two computers use the server computer's LAN IPv4 address and permit the selected port through the firewall.

### C++ line encoding
`g++ LineEncoding.cpp -o LineEncoding` then `./LineEncoding` (Windows: `LineEncoding.exe`).

### C++ PCAP analyzer (Assignment 17)
Requires Wireshark/Npcap plus the Npcap SDK (headers and import library). Build with the SDK paths, for example:
`g++ PacketAnalyzer.cpp -o PacketAnalyzer.exe -I"C:/npcap-sdk/Include" -L"C:/npcap-sdk/Lib/x64" -lwpcap -lws2_32`
Save a Wireshark capture as classic `.pcap`, then pass its filename to the program. The parser handles Ethernet + IPv4 + TCP/UDP frames.

## Wireshark display filters
- Hamming TCP: `tcp.port == 5000`
- CRC TCP: `tcp.port == 5001`
- ARQ / Go-Back-N / Selective Repeat UDP: `udp.port == 5000`
- TCP hello/file/calculator: `tcp.port == 3333`
- TCP audio/video: `tcp.port == 3334`
- UDP file transfer: `udp.port == 5000`
- TCP multithreaded chat: `tcp.port == 5000`
- UDP multithreaded chat: `udp.port == 5001`


## Assignment-wise run commands

| Sr. No. | Program / procedure | Run command(s) |
|---|---|---|
| 1 | `LineEncoding.cpp` | Compile and run; enter bits and select encoding from menu. |
| 2 | Packet Tracer | Follow `02_PacketTracer/PacketTracer_Instructions.md`. |
| 3 | `HammingPeer.java` | `java HammingPeer server` then `java HammingPeer client [serverIP]`. |
| 4 | `CRCPeer.java` | `java CRCPeer server` then `java CRCPeer client [serverIP]`. |
| 5 | `OneBitARQ.java` | `java OneBitARQ receiver` then `java OneBitARQ sender`. |
| 6 | `GoBackN.java` | `java GoBackN receiver` then `java GoBackN sender`. |
| 7 | `SelectiveRepeat.java` | `java SelectiveRepeat receiver` then `java SelectiveRepeat sender`. |
| 8 | OSPFv2 | Follow the OSPF section in the Packet Tracer instructions. |
| 9 | RIP | Follow the RIP section in the Packet Tracer instructions. |
| 10 | TCP hello/file | In separate terminals run `java ServerTCP` and `java ClientTCP [serverIP]`. |
| 11 | TCP calculators | In separate terminals run `java ServerTCP` and `java ClientTCP [serverIP]`. |
| 12 | TCP audio/video | In separate terminals run `java Server` and `java Client [serverIP]`. |
| 13 | UDP file transfer | `java UDPFileTransfer receiver` then `java UDPFileTransfer sender [receiverIP]`. |
| 14 | Wireshark packet formats | Follow `14_Packet_Formats/Packet_Formats_Guide.md`. |
| 15 | Subnetting | Follow the subnetting section in the Packet Tracer instructions. |
| 17 | Offline PCAP parser | Compile with Npcap SDK, capture/save `.pcap`, run `PacketAnalyzer.exe`. |
| 18 | TCP multithreaded chat | Run `java TCPServer`, then run `java TCPClient [serverIP]` in each client terminal. |
| 19 | UDP multithreaded chat | Run `java UDPChat` on both peers; enter each peer's local port, IP and the other peer's port. |

For assignments 3–7, 10–13 and 18–19, compile the Java source first using `javac FileName.java`. Run each command from the directory containing that source file. Use different ports on different assignments only when they are run simultaneously; these are intended as separate practicals.


## Important CRC note (Assignment 4)
CRC is fundamentally an error-detection method. The practical's optional one-bit correction demonstration tests each possible single-bit flip and accepts a candidate only if it produces a valid CRC remainder. This is valid only under the explicit assumption that at most one bit was corrupted; it is not general-purpose CRC correction. In the exam, describe CRC primarily as error detection.

## ARQ implementation consistency
One-Bit ARQ toggles its sequence/expected bit using `1 - value`. Go-Back-N uses `base` and `end` for each transmission window and separate `sender()` and `receiver()` methods. The programs retain command-line role selection (`sender` or `receiver`).
