package chip;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Random;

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

                case 0x0000: //Multi-case
                    switch(opcode & 0x00FF)
                    {
                        case 0x00E0: //00E0: Clear Screen
                            for(int i = 0; i < display.length; i++)
                            {
                                display[i]=0;
                            }
                            pc+=2;
                            needRedraw=true;
                            break;

                        case 0x00EE: //00EE: Returns from Subroutine
                            StackPointer--;
                            pc = (char)(stack[StackPointer]+2);
                            break;

                        default: //0NNN: Calls RCA 1802 Program at address NNN
                            System.err.println("UNSUPPORTED OPCODE");
                            System.exit(0);
                            break;
                    }
                    break;

                case 0x1000: {//1NNN: Jumps to address NNN
                    int nnn = opcode & 0x0FFF;
                    pc = (char)nnn;
                    break;
                }
                case 0x2000: //2NNN: Calls Subroutine at NNN
                {
                    stack[StackPointer] = pc;
                    StackPointer++;
                    pc = (char) (opcode & 0x0FFF);
                    ;
                    break;
                }

                case 0x3000: {// 3XNN: Skips the next instruction if VX equals NN
                    int x = (opcode & 0x0F00) >> 8;
                    int nn = (opcode & 0x00FF);
                    if (v[x] == nn)
                        pc += 4;
                    else
                        pc += 2;
                    break;
                }

                case 0x4000: //4XNN: Skip the next instruction if VX != NN
                {
                    int x = (opcode & 0x0F00) >> 8;
                    int nn = (opcode & 0x00FF);
                    if(v[x] != nn)
                        pc+=4;
                    else
                        pc+=2;
                    break;
                }

                case 0x5000: //5XY0: Skips the next instruction if VX equals VY
                {
                    int x = (opcode & 0x0F00) >> 8;
                    int y = (opcode & 0x00F0) >> 4;
                    if(v[x] == v[y])
                        pc+=4;
                    else
                        pc+=2;
                    break;
                }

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
                        case 0x0000: //8XY0: Sets VX to the value of VY
                        {
                            int x = (opcode & 0x0F00) >> 8;
                            int y = (opcode & 0x00F0) >> 4;
                            v[x] = v[y];
                            pc+=2;
                            break;
                        }

                        case 0x0001: //8XY1: Sets VX to VX or VY
                        {
                            int x = (opcode & 0x0F00) >> 8;
                            int y = (opcode & 0x00F0) >> 4;
                            v[x] = (char)((v[x] | v[y]) & 0xFF);
                            pc+=2;
                            break;
                        }

                        case 0x0002://8XY2 : Sets VX to VX AND VY.
                        {
                            int x = (opcode & 0x0F00) >> 8;
                            int y = (opcode & 0x00F0) >> 4;
                            v[x] = (char)(v[x] & v[y]);
                            pc+=2;
                            break;
                        }

                        case 0x0003: //8XY3: Sets VX to VX xor VY
                        {
                            int x = (opcode & 0x0F00) >> 8;
                            int y = (opcode & 0x00F0) >> 4;
                            v[x] = (char)((v[x] ^ v[y]) & 0xFF);
                            pc+=2;
                            break;
                        }

                        case 0x0004: //Adds VY to  VX. VF is set to 1 when carry applies
                        {
                            int x = (opcode & 0x0F00) >> 8;
                            int y = (opcode & 0x00F0) >> 4;
                            if(v[y] > 255 - v[x])
                                v[0xF] = 1;
                            else
                                v[0xF] = 0;
                            v[x] = (char)((v[x] + v[y]) & 0xFF);
                            pc+=2;
                            break;
                        }

                        case 0x0005: //VY is subtracted from VX, VF is set to 0 when there is a borrow else 1
                        {
                            int x = (opcode & 0x0F00) >> 8;
                            int y = (opcode & 0x00F0) >> 4;
                            if(v[x] > v[y])
                            {
                                v[0xF] = 1;
                            }
                            else
                            {
                                v[0xF] = 0;
                            }
                            v[x] = (char)((v[x] - v[y]) & 0xFF);
                            pc+=2;
                           break;
                        }

                        case 0x0006: //8XY6: Shift VX right by one, VF is set to the least significant bit of VX
                        {
                            int x = (opcode & 0xF000) >> 8;
                            v[0xF] = (char)(v[x] & 0x1);
                            v[x] = (char)(v[x] >> 1);
                            pc+=2;
                            break;
                        }

                        case 0x0007: //8XY7: Sets VX to VY minus VX. VF is set to 0 when there's a borrow, and 1 when there isn't
                        {
                            int x = (opcode & 0x0F00) >> 8;
                            int y = (opcode & 0x00F0) >> 4;
                            if(v[x] > v[y])
                                v[0xF] = 0;
                            else
                                v[0xF] = 1;
                            v[x] =(char)((v[y] - v[x]) & 0xFF);
                            pc+=2;
                            break;
                        }

                        case 0x000E: //8XYE: Shifts VX left by one. VF is set to the value of the most significant bit of VX before the shift
                        {
                            int x = (opcode & 0xF000) >> 8;
                            v[0xF] = (char)(v[x] & 0x80);
                            v[x] = (char)(v[x] << 1);
                            pc+=2;
                            break;
                        }

                        default:
                            System.err.println("UNSUPPORTED OPCODE");
                            System.exit(0);
                            break;
                    }
                    break;

                case 0x9000: //9XY0: Skips the next instruction if VX doesn't equal VY
                {
                    int x = (opcode & 0x0F00) >> 8;
                    int y = (opcode & 0x00F0) >> 4;
                    if(v[x] != v[y])
                        pc+=4;
                    else
                        pc+=2;
                    break;
                }

                case 0xA000://ANNN: Sets I to NNN
                {
                    I = (char) (opcode & 0x0FFF);
                    pc += 2;
                    break;
                }

                case 0xB000: //BNNN: Jumps to the address NNN plus V0
                {
                    int nnn = opcode & 0x0FFF;
                    int extra = v[0] & 0xFF;
                    pc = (char)(nnn + extra);
                    break;
                }

                case 0xC000: //CXNN: Set VX to a random number and NN
                {
                    int x = (opcode & 0x0F00) >> 8;
                    int nn = (opcode & 0x00FF);
                    int randomNumber = new Random().nextInt(256) & nn;
                    v[x] = (char)randomNumber;
                    pc+=2;
                    break;
                }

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

                                totalX = totalX % 64;
                                totalY = totalY % 32;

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

                case 0xE000: //
                {
                   switch(opcode & 0x00FF)
                   {
                       case 0x009E: //EX9E: Skip the next instruction if the ke VX is pressed
                       {
                           int x = (opcode & 0x0F00) >> 8;
                           int key = v[x];
                           if (keys[key] == 1) {
                               pc += 4;
                           } else {
                               pc += 2;
                           }
                           break;
                       }
                       case 0x00A1: //EXA1: Skip the next instruction if the key VX is NOT pressed
                       {
                           int x = (opcode & 0x0F00) >> 8;
                           int key = v[x];
                           if (keys[key] == 0) {
                               pc += 4;
                           } else {
                               pc += 2;
                           }
                           break;
                       }

                       default:
                           System.err.println("UNEXISTING OPCODE");
                           System.exit(0);
                           return;
                   }
                   break;
                }

                case 0xF000:

                    switch(opcode & 0x00FF)
                    {
                        case 0x0007: //FX07: Set VX to the value of delay timer
                        {
                            int x = (opcode & 0x0F00) >> 8;
                            v[x] = (char)delay_timer;
                            pc+=2;
                            break;
                        }

                        case 0x000A: //FX0A: A key press is awaited, and then stored in VX
                        {
                            int x = (opcode & 0x0F00) >> 8;
                            for(int i = 0; i < keys.length; i++)
                            {
                                if (keys[i] == 1)
                                {
                                    v[x] = (char) i;
                                    pc += 2;
                                    break;
                                }
                            }
                            break;
                        }

                        case 0x0015: //FX15: Sets delay Timer to v[X]
                        {
                            int x = (opcode & 0x0F00) >> 8;
                            delay_timer =v[x];
                            pc+=2;
                            break;
                        }

                        case 0x0018: //FX18: Set the sound timer to v[x]
                        {
                            int x =  (opcode & 0x0F00) >> 8;
                            sound_timer = v[x];
                            pc+=2;
                            break;
                        }

                        case 0x001E: //FX1E: Adds VX to I
                        {
                            int x = (opcode  & 0x0F00) >> 8;
                            I = (char)(I + v[x]);
                            pc+=2;
                            break;
                        }

                        case 0x0029: //FX29: Sets I to the location of the sprite for the character VX
                        {
                            int x = (opcode & 0x0F00) >> 8;
                            int character = v[x];
                            I = (char)(0x050 + (character * 5));
                            pc+=2;
                            break;
                        }

                        case 0x0033: //FX33 stores a binary coded decimal value vx in I, I+1 and I+2
                        {
                            int x= (opcode & 0x0F00) >> 8;
                            int value = v[x];
                            int hundreds = (value-(value%100))/100;
                            value -= hundreds*100;
                            int tens = (value-(value%10))/10;
                            value -= tens*10;
                            memory[I] = (char)hundreds;
                            memory[I+1] = (char)tens;
                            memory[I+2] = (char)value;
                            pc+=2;
                        break;
                        }

                        case 0x0055: //FX55 Stores V0 to VX in memory starting at address I
                        {
                            int x = (opcode & 0x0F00) >> 8;
                            for(int i=0; i<=x; i++)
                            {
                                memory[I + i] = v[i];
                            }
                            pc+=2;
                            break;
                        }

                        case 0x0065: //FX65 Fills V0 to VX with values from I
                        {
                            int x = (opcode & 0x0F00) >> 8;
                            for(int i=0; i<=x; i++)
                            {
                                v[i]=memory[I+i];
                            }
                            I = (char)(I + x +1);
                            pc+=2;
                            break;
                        }
                        default:
                            System.err.println("UNSUPPORTED OPCODE");
                            System.exit(0);
                    }
                break;

                default:
                    System.err.println("UNSUPPORTED OPCODE");
                    System.exit(0);
            }
            if(sound_timer > 0)
                sound_timer--;
            Audio.playSound("./beep-02.wav");
            if(delay_timer > 0)
                delay_timer--;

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
    public void setKeyBuffer(int[] keyBuffer)
    {
        for(int i=0; i<keys.length; i++)
        {
            keys[i] = (byte)keyBuffer[i];
        }
    }
}