# Packet Tracer Practicals – Instructions

This document covers Sr. Nos. 2, 8, 9 and 15. Use Packet Tracer's **Automatically Choose Connection Type** if the exact cable type is uncertain.

## Assignment 2 – Small wired/wireless network, commands, switch and router

### A. Wired LAN using a switch
1. Add one **2960 switch** and two **PC-PT** devices.
2. Connect PC0 FastEthernet0 to Switch Fa0/1 and PC1 FastEthernet0 to Switch Fa0/2 using Copper Straight-Through.
3. On PC0: Desktop → IP Configuration → IP `192.168.1.1`, mask `255.255.255.0`.
4. On PC1: IP `192.168.1.2`, mask `255.255.255.0`.
5. On PC0 Command Prompt run `ping 192.168.1.2`.

### B. Wired LAN using a hub
1. Add a **Hub-PT** and two PCs.
2. Connect each PC FastEthernet0 to a hub port.
3. Set PC addresses to `192.168.2.1/24` and `192.168.2.2/24`.
4. Ping the other PC.

### C. Wireless LAN using an access point
1. Add an **AccessPoint-PT** and two **Laptop-PT** devices.
2. Configure the AP: Config → Port 1 (or Wireless) → SSID `MyWiFi`; set WPA2-PSK and a passphrase if those options are available in the selected AP model.
3. If a laptop has no wireless interface, open Physical, power it off, install a compatible wireless module, then power it on.
4. On each laptop open Desktop → PC Wireless, select `MyWiFi`, and connect using the passphrase.
5. Assign laptop IPs `192.168.3.1/24` and `192.168.3.2/24` (same subnet).
6. Ping from one laptop to the other.

### D. Common networking commands
Run these in a real Windows/Linux terminal. Packet Tracer's simulated PC command prompt supports only a subset.

| Purpose | Windows | Linux / other |
|---|---|---|
| Test reachability | `ping address` | `ping address` |
| Show IP config | `ipconfig` | `ifconfig` or `ip addr` |
| Trace route | `tracert address` | `traceroute address` |
| Path analysis | `pathping address` | `traceroute` (or `mtr`) |
| ARP table | `arp -a` | `arp -a` / `ip neigh` |
| Connections | `netstat -an` | `netstat -an` / `ss -an` |
| NetBIOS status | `nbtstat -n` | No direct standard equivalent |
| DNS lookup | `nslookup domain` | `nslookup domain` / `dig domain` |
| Routing table | `route print` | `ip route` |
| Port scan | `nmap target` | `nmap target` |

### E. Switch port assignment
1. Add a 2960 switch and two PCs. Connect PC0 to Fa0/1 and PC1 to Fa0/2.
2. On the switch CLI:

```text
enable
configure terminal
hostname S1
interface fastEthernet 0/1
switchport mode access
no shutdown
exit
interface fastEthernet 0/2
switchport mode access
no shutdown
exit
end
show interfaces status
show mac address-table
show running-config
```

### F. Basic router configuration
1. Add a 2911 router, a 2960 switch and two PCs. Connect router G0/0 to switch; connect both PCs to switch.
2. Router CLI:

```text
enable
configure terminal
hostname R1
interface gigabitEthernet 0/0
ip address 192.168.1.1 255.255.255.0
no shutdown
end
show ip interface brief
```
3. Set PC0 to `192.168.1.2/24`, gateway `192.168.1.1`; PC1 to `192.168.1.3/24`, gateway `192.168.1.1`.
4. Ping the router and the other PC.

## Assignment 8 – Dynamic Routing Deployment via Single-Area OSPFv2

### Topology and addressing
Use three 2911 routers (R0, R1, R2), three 2960 switches and three PCs. Connect each router G0/0 to its local switch. Connect R0 G0/1 to R1 G0/1, and R1 G0/2 to R2 G0/1. Router-router Ethernet links can use Copper Crossover or Automatic.

| Device/interface | IP address | Mask | Gateway (PC only) |
|---|---|---|---|
| R0 G0/0 | 192.168.1.1 | 255.255.255.0 | – |
| PC0 | 192.168.1.2 | 255.255.255.0 | 192.168.1.1 |
| R0 G0/1 | 10.0.0.1 | 255.255.255.252 | – |
| R1 G0/1 | 10.0.0.2 | 255.255.255.252 | – |
| R1 G0/0 | 192.168.2.1 | 255.255.255.0 | – |
| PC1 | 192.168.2.2 | 255.255.255.0 | 192.168.2.1 |
| R1 G0/2 | 10.0.0.5 | 255.255.255.252 | – |
| R2 G0/1 | 10.0.0.6 | 255.255.255.252 | – |
| R2 G0/0 | 192.168.3.1 | 255.255.255.0 | – |
| PC2 | 192.168.3.2 | 255.255.255.0 | 192.168.3.1 |

Configure PC addresses through Desktop → IP Configuration.

### R0 CLI
```text
enable
configure terminal
hostname R0
interface gigabitEthernet 0/0
ip address 192.168.1.1 255.255.255.0
no shutdown
exit
interface gigabitEthernet 0/1
ip address 10.0.0.1 255.255.255.252
no shutdown
exit
router ospf 1
network 192.168.1.0 0.0.0.255 area 0
network 10.0.0.0 0.0.0.3 area 0
end
```

### R1 CLI
```text
enable
configure terminal
hostname R1
interface gigabitEthernet 0/0
ip address 192.168.2.1 255.255.255.0
no shutdown
exit
interface gigabitEthernet 0/1
ip address 10.0.0.2 255.255.255.252
no shutdown
exit
interface gigabitEthernet 0/2
ip address 10.0.0.5 255.255.255.252
no shutdown
exit
router ospf 1
network 192.168.2.0 0.0.0.255 area 0
network 10.0.0.0 0.0.0.3 area 0
network 10.0.0.4 0.0.0.3 area 0
end
```

### R2 CLI
```text
enable
configure terminal
hostname R2
interface gigabitEthernet 0/0
ip address 192.168.3.1 255.255.255.0
no shutdown
exit
interface gigabitEthernet 0/1
ip address 10.0.0.6 255.255.255.252
no shutdown
exit
router ospf 1
network 192.168.3.0 0.0.0.255 area 0
network 10.0.0.4 0.0.0.3 area 0
end
```

Verify on routers using `show ip ospf neighbor`, `show ip route`, and `show ip interface brief`. OSPF routes appear with `O`. From PC0, ping `192.168.3.2`.

## Assignment 9 – Dynamic Routing Deployment via RIP

Use **the same topology and IP addresses as Assignment 8**. Configure interface IP addresses and `no shutdown` exactly as above. Remove/avoid OSPF configuration and enter RIP instead.

### R0
```text
router rip
version 2
no auto-summary
network 192.168.1.0
network 10.0.0.0
end
```

### R1
```text
router rip
version 2
no auto-summary
network 192.168.2.0
network 10.0.0.0
end
```

### R2
```text
router rip
version 2
no auto-summary
network 192.168.3.0
network 10.0.0.0
end
```

Verify with `show ip protocols` and `show ip route`. RIP-learned routes are marked `R`. Test PC0 ping `192.168.3.2`.

**Difference:** OSPF uses `router ospf 1`, wildcard masks and an area (area 0 here); RIP uses `router rip`, `version 2`, and classful network statements without wildcard masks or areas. OSPF selects paths using cost; RIP uses hop count.

## Assignment 15 – Subnetting and testing IP addressing schemes

Example: divide `192.168.1.0/24` into four equal subnets.

- Need 4 subnets → borrow 2 host bits → new prefix `/26`.
- Subnet mask: `255.255.255.192`.
- Block size: `256 - 192 = 64`.

| Subnet | Network | Usable host range | Broadcast |
|---|---|---|---|
| 1 | 192.168.1.0/26 | 192.168.1.1–192.168.1.62 | 192.168.1.63 |
| 2 | 192.168.1.64/26 | 192.168.1.65–192.168.1.126 | 192.168.1.127 |
| 3 | 192.168.1.128/26 | 192.168.1.129–192.168.1.190 | 192.168.1.191 |
| 4 | 192.168.1.192/26 | 192.168.1.193–192.168.1.254 | 192.168.1.255 |

### Packet Tracer setup
1. Add two PCs and one router (or use separate LANs on a router if your lab asks for inter-subnet communication).
2. For a simple same-subnet test, connect two PCs to a switch and assign addresses from one subnet, e.g. PC0 `192.168.1.10`, PC1 `192.168.1.20`, mask `255.255.255.192`.
3. Ping PC1 from PC0.
4. To test different subnets, connect router interfaces/subinterfaces to the corresponding LANs, assign each interface an address from its subnet, and set each PC's default gateway to that interface address. Ensure interfaces are enabled with `no shutdown`.
5. Use `ipconfig` and `ping` to verify addressing and reachability.
