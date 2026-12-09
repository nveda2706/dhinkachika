# Assignment 14 – Analyze Ethernet, IP, TCP and UDP packet formats

1. Open Wireshark and select the active wired or wireless network interface.
2. Start capture. Generate traffic by opening a website, running `ping`, or transferring a file.
3. Stop capture and apply filters below to inspect each protocol.

| Protocol | Wireshark display filter | Fields to identify |
|---|---|---|
| Ethernet II | `eth` | Destination MAC, Source MAC, Type |
| IPv4 | `ip` | Version, Header Length, Total Length, TTL, Protocol, Source IP, Destination IP |
| TCP | `tcp` | Source Port, Destination Port, Sequence Number, Acknowledgment Number, Flags, Window Size |
| UDP | `udp` | Source Port, Destination Port, Length, Checksum |

Click a packet, expand **Frame**, **Ethernet II**, **Internet Protocol Version 4**, and **Transmission Control Protocol** or **User Datagram Protocol** in the Packet Details pane. Record the field values from the selected packet. The Packet Bytes pane shows the corresponding raw bytes.

To generate TCP traffic use a TCP practical (e.g. port 3333); for UDP use a UDP practical (e.g. port 5000). Capture both endpoints' traffic when possible. This experiment is protocol-field observation in Wireshark; Assignment 17 contains the C++ offline PCAP parser.
