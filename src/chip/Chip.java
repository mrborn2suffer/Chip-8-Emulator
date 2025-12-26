package chip;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class Chip {

    private char[] memory;
    private char[] v;
    private char I;
    private char pc;

    private char stack[];
    private int StackPointer;

    private int delay_timer;
    private int sound_timer;

    private byte[] keys;

    private byte[] display;
    private boolean needRedraw;
    public void init()
    {
        memory= new char[4096];
        v=new char[16];
        I=0x0;
        pc=0x200;

        stack= new char[16];
        StackPointer=0;

        delay_timer=0;
        sound_timer=0;

        keys=new byte[16];
        display=new byte[64*32];
        needRedraw = false;

        loadFontSet();
    }

    public void run()
    {
        //FETCH OPCODE
        char opcode = (char)((memory[pc] << 8) | memory[pc+1]);
        System.out.print(Integer.toHexString(opcode) + ": ");

        //DECODE THE OPCODE
            switch(opcode & 0xF000)
            {
                case 0x1000: //1NNN: Jumps to address NNN
                    System.err.println("UNSUPPORTED OPCODE");
                    System.exit(0);
                    break;

                case 0x2000: //2NNN: Calls Subroutine at NNN
                    stack[StackPointer]=pc;
                    StackPointer++;
                    pc=(char)(opcode & 0x0FFF);;
                    break;

                case 0x3000: // 3XNN: Skips the next instruction if VX equals NN
                    System.err.println("UNSUPPORTED OPCODE");
                    System.exit(0);
                    break;

                case 0x6000: { //6XNN: Set VX to NN
                    int x = (opcode & 0x0F00) >> 8;
                    v[x] = (char) (opcode & 0x00FF);
                    pc += 2;
                    break;
                }

                case 0x7000: { //8XNN: Adds NN to VX
                    int x = (opcode & 0x0F00) >> 8;
                    int nn = (opcode & 0x00FF);
                    v[x] = (char) ((v[x] + nn) & 0xFF);
                    pc += 2;
                    break;
                }

                case 0x8000: //Contains more data in last nibble
                    switch(opcode & 0x000F)
                    {
                        case 0x0000: //8XY0 : Sets VX to the value of VY.
                        default:
                            System.err.println("UNSUPPORTED OPCODE");
                            System.exit(0);
                            break;
                    }
                    break;

                case 0xA000: //ANNN: Sets I to NNN
                    I = (char)(opcode & 0x0FFF);
                    pc+=2;
                break;

                case 0xD000: { //DXYN: Draw a sprite (X,Y) size (8,N). Sprite is located at I.
                    //Drawing by XOR-ing to the screen
                    //Check collision and set V[0xF]
                    //Read the image from I

                    int x = v[(opcode & 0x0F00) >> 8];
                    int y = v[(opcode & 0x00F0) >> 4];
                    int height = opcode & 0x000F;

                    v[0xF] = 0;

                    for (int _y=0; _y<height; _y++)
                    {
                        int line = memory[I + _y];
                        for (int _x=0; _x<8; _x++)
                        {
                            int pixel = line & (0x80 >> _x);
                            if(pixel != 0)
                            {
                                int totalX = x + _x;
                                int  totalY = y + _y;
                                int index = totalY * 64 + totalX;

                                if(display[index] == 1)
                                    v[0xF] = 1;

                                display[index] ^=1;
                            }
                        }
                    }
                    pc += 2;
                    needRedraw = true;
                    break;
                }

                default:
                    System.err.println("UNSUPPORTED OPCODE");
                    System.exit(0);
            }

        //EXECUTE THE OPCODE
    }
    public byte[] getDisplay()
    {
        return display;
    }
    public boolean needsRedraw()
    {
       return needRedraw;
    }
    public void removeDrawFlag()
    {
        needRedraw = false;
    }

    public void loadProgram(String file)
    {
        DataInputStream input = null;
        try {
            input = new DataInputStream(new FileInputStream(new File(file)));
            int offset = 0;
            while(input.available()>0)
            {
                memory[0x200 + offset] = (char)(input.readByte() & 0xFF);
                offset++;
            }

        } catch(IOException e)
        {
            e.printStackTrace();
            System.exit(0);
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (IOException ex) {}
            }
        }
    }
    public void loadFontSet()
    {
        for(int i=0;i<ChipData.fontset.length;i++)
        {
            memory[0x50 + i] = (char)(ChipData.fontset[i] & 0xFF);
        }
    }
}