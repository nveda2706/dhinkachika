#include <iostream>
#include <iomanip>
#include <pcap.h>
#include <winsock2.h>
#include <ws2tcpip.h>
#include <cstring>
using namespace std;
#pragma pack(push,1)
struct EthernetHeader { u_char dest[6]; u_char src[6]; u_short type; };
struct IPv4Header { u_char versionLength; u_char service; u_short totalLength; u_short identification; u_short flagsOffset; u_char ttl; u_char protocol; u_short checksum; u_int srcIP; u_int destIP; };
struct TCPHeader { u_short srcPort,destPort; u_int seq,ack; u_char offset; u_char flags; u_short window,checksum,urgent; };
struct UDPHeader { u_short srcPort,destPort,length,checksum; };
#pragma pack(pop)
void printMAC(const u_char* mac){for(int i=0;i<6;i++){if(i)cout<<":";cout<<hex<<setw(2)<<setfill('0')<<(int)mac[i];}cout<<dec<<setfill(' ')<<"\n";}
string printIP(u_int ip){in_addr a{};a.s_addr=ip;return inet_ntoa(a);}
void analysePacket(const u_char* packet, bpf_u_int32 length){
 if(length<sizeof(EthernetHeader)){cout<<"Truncated Ethernet frame\n";return;}
 auto eth=reinterpret_cast<const EthernetHeader*>(packet);
 cout<<"Ethernet\n Source MAC: ";printMAC(eth->src);cout<<" Destination MAC: ";printMAC(eth->dest);
 u_short type=ntohs(eth->type);cout<<" EtherType: 0x"<<hex<<type<<dec<<"\n";
 if(type!=0x0800){cout<<"Not IPv4; skipping network/transport parsing.\n";return;}
 size_t offset=sizeof(EthernetHeader);if(length<offset+sizeof(IPv4Header)){cout<<"Truncated IPv4 header\n";return;}
 auto ip=reinterpret_cast<const IPv4Header*>(packet+offset);size_t ipLen=(ip->versionLength&0x0F)*4;
 if(ipLen<20||length<offset+ipLen){cout<<"Invalid/truncated IPv4 header\n";return;}
 cout<<"IPv4\n Source IP: "<<printIP(ip->srcIP)<<"\n Destination IP: "<<printIP(ip->destIP)<<"\n TTL: "<<(int)ip->ttl<<"\n Protocol: "<<(int)ip->protocol<<"\n Header length: "<<ipLen<<" bytes\n";
 offset+=ipLen;
 if(ip->protocol==6){if(length<offset+sizeof(TCPHeader)){cout<<"Truncated TCP header\n";return;}auto tcp=reinterpret_cast<const TCPHeader*>(packet+offset);size_t tcpLen=((tcp->offset>>4)&0x0F)*4;if(tcpLen<20||length<offset+tcpLen){cout<<"Invalid/truncated TCP header\n";return;}cout<<"TCP\n Source port: "<<ntohs(tcp->srcPort)<<"\n Destination port: "<<ntohs(tcp->destPort)<<"\n Sequence: "<<ntohl(tcp->seq)<<"\n Acknowledgment: "<<ntohl(tcp->ack)<<"\n Flags: 0x"<<hex<<(int)tcp->flags<<dec<<"\n";}
 else if(ip->protocol==17){if(length<offset+sizeof(UDPHeader)){cout<<"Truncated UDP header\n";return;}auto udp=reinterpret_cast<const UDPHeader*>(packet+offset);cout<<"UDP\n Source port: "<<ntohs(udp->srcPort)<<"\n Destination port: "<<ntohs(udp->destPort)<<"\n Length: "<<ntohs(udp->length)<<"\n";}
 else cout<<"Other transport protocol.\n";
}
int main(){char filename[512],error[PCAP_ERRBUF_SIZE];cout<<"Enter PCAP file name: ";cin.getline(filename,sizeof(filename));pcap_t* handle=pcap_open_offline(filename,error);if(!handle){cerr<<"Error opening PCAP: "<<error<<"\n";return 1;}if(pcap_datalink(handle)!=DLT_EN10MB){cerr<<"This program expects Ethernet-link PCAP files.\n";pcap_close(handle);return 1;}pcap_pkthdr* header=nullptr;const u_char* packet=nullptr;int result,count=0;while((result=pcap_next_ex(handle,&header,&packet))==1){cout<<"\n========== PACKET "<<++count<<" ("<<header->caplen<<" bytes) ==========\n";analysePacket(packet,header->caplen);}if(result==-1)cerr<<"Read error: "<<pcap_geterr(handle)<<"\n";cout<<"\nTotal packets analysed: "<<count<<"\n";pcap_close(handle);return 0;}
