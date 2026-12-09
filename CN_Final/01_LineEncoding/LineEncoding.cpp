#include <iostream>
#include <algorithm>
#include <vector>
#include <string>
using namespace std;

void printWaveform(vector<int> levels, string bits,
                   int samplesPerBit = 1)
{
    const int W = 7;  // Width of each sample interval

    int n = levels.size();

    if (n != (int)bits.length() * samplesPerBit)
    {
        cout << "Invalid waveform data!\n";
        return;
    }

    int width = n * W + 1;

    // 5 rows: voltage levels and transition spaces
    vector<string> graph(5, string(width, ' '));

    // Map voltage to row
    auto getRow = [](int v)
    {
        if (v == 1) return 0;
        if (v == 0) return 2;
        return 4;
    };

    // 1. Draw horizontal voltage lines
    for (int i = 0; i < n; i++)
    {
        int row = getRow(levels[i]);

        int start = i * W;
        int end = (i + 1) * W;

        for (int x = start; x < end; x++)
        {
            graph[row][x] = '-';
        }
    }

    // 2. Draw vertical bit/sample boundaries
    for (int i = 1; i < n; i++)
    {
        int x = i * W;

        int oldRow = getRow(levels[i - 1]);
        int newRow = getRow(levels[i]);

        if (oldRow == newRow)
        {
            // Same voltage: mark the boundary
            graph[oldRow][x] = '+';

            // Small vertical boundary markers
            for (int y = 1; y < 4; y += 2)
                graph[y][x] = ':';
        }
        else
        {
            // Different voltage: draw actual transition
            int top = min(oldRow, newRow);
            int bottom = max(oldRow, newRow);

            graph[top][x] = '+';
            graph[bottom][x] = '+';

            for (int y = top + 1; y < bottom; y++)
            {
                graph[y][x] = '|';
            }

            // Mark any remaining boundary row
            for (int y = 1; y < 4; y += 2)
            {
                if (graph[y][x] == ' ')
                    graph[y][x] = ':';
            }
        }
    }

    // 3. Mark the ending point
    int lastRow = getRow(levels[n - 1]);
    graph[lastRow][width - 1] = '+';

    // 4. Print waveform
    cout << "\nWAVEFORM\n\n";

    cout << "(+1) " << graph[0] << endl;
    cout << "     " << graph[1] << endl;
    cout << "( 0) " << graph[2] << endl;
    cout << "     " << graph[3] << endl;
    cout << "(-1) " << graph[4] << endl;

    // 5. Print bit labels at exact center of each bit
    string labels(width, ' ');

    int bitWidth = W * samplesPerBit;

    for (int i = 0; i < (int)bits.length(); i++)
    {
        int center = i * bitWidth + bitWidth / 2;
        labels[center] = bits[i];
    }

    cout << "\n     " << labels << endl;
}

vector<int> unipolarNRZ(const string& bits)
{
    vector<int> v;

    for (char b : bits)
    {
        v.push_back(b == '1' ? 1 : 0);
    }

    return v;
}

vector<int> polarNRZL(const string& bits)
{
    vector<int> v;

    for (char b : bits)
    {
        v.push_back(b == '1' ? 1 : -1);
    }

    return v;
}

vector<int> polarNRZI(const string& bits)
{
    vector<int> v;
    int current = -1;

    for (char b : bits)
    {
        if (b == '1')
        {
            current = -current;
        }
        v.push_back(current);
    }

    return v;
}

vector<int> polarRZ(const string& bits)
{
    vector<int> v;

    for (char b : bits)
    {
        v.push_back(b == '1' ? 1 : -1);
        v.push_back(0);
    }

    return v;
}

vector<int> bipolarRZ(const string& bits)
{
    vector<int> v;
    int pulse = 1;

    for (char b : bits)
    {
        if (b == '1')
        {
            v.push_back(pulse);
            pulse = -pulse;
        }
        else
        {
            v.push_back(0);
        }
        v.push_back(0);
    }

    return v;
}

vector<int> manchester(const string& bits)
{
    vector<int> v;

    for (char b : bits)
    {
        if (b == '1')
        {
            v.push_back(1);
            v.push_back(-1);
        }
        else
        {
            v.push_back(-1);
            v.push_back(1);
        }
    }

    return v;
}

vector<int> differentialManchester(const string& bits)
{
    vector<int> v;
    int level = 1;

    for (char b : bits)
    {
        if (b == '0')
        {
            level = -level;
        }
        v.push_back(level);
        level = -level;
        v.push_back(level);
    }

    return v;
}

int main()
{
    string bits;
    cout << "Enter a binary bit string: ";
    cin >> bits;

    for (char b : bits)
    {
        if (b != '0' && b != '1')
        {
            cout << "Invalid bit string.\n";
            return 1;
        }
    }

    int choice;
    do
    {
        cout << "\n1.Unipolar NRZ  2.Polar NRZ-L  3.NRZ Inverted (NRZ-I)\n"
             << "4.Polar RZ  5.Bipolar RZ  6.Manchester  7.Differential Manchester  0.Exit\nChoice: ";

        if (!(cin >> choice))
        {
            return 0;
        }

        switch (choice)
        {
            case 1:
                printWaveform(unipolarNRZ(bits), bits);
                break;
            case 2:
                printWaveform(polarNRZL(bits), bits);
                break;
            case 3:
                printWaveform(polarNRZI(bits), bits);
                break;
            case 4:
                printWaveform(polarRZ(bits), bits, 2);
                break;
            case 5:
                printWaveform(bipolarRZ(bits), bits, 2);
                break;
            case 6:
                printWaveform(manchester(bits), bits, 2);
                break;
            case 7:
                printWaveform(differentialManchester(bits), bits, 2);
                break;
            case 0:
                break;
            default:
                cout << "Invalid choice.\n";
        }
    } while (choice != 0);

    return 0;
}
