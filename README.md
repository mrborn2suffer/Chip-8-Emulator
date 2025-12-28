------------------------------------------------------------------------------------------------------------------

                                                   CHIP 8 EMULATOR 

------------------------------------------------------------------------------------------------------------------

A CHIP-8 Emulator is a program that allows you to run games and applications designed for the CHIP-8 virtual machine, which was created for early microcomputers. It interprets the instructions of CHIP-8 programs.


🔺**Components of a Chip 8 Emulator :** 

- Memory 
- Data Registers
- Stack
- Timers
    - Delay Timer
    - Sound Timer
- Input (Keyboard / Hex Keyboard)
- Graphics & Sound
- Opcode
 <br>

🔺**Points :**

-  Chip 8 Emulator has 4096 (0x1000) memory locations, all of which are 8 bits (a byte).
-  The CHIP-8 interpreter itself occupies the first 512 bytes of the memory space.
-  CHIP-8 has 16 8-bit data registers named V0 to VF.
-  Display Resolution : 640 x 320 px.
-  CHIP-8 has 35 opcodes, which are all two bytes long.
-   The opcodes are listed below in hexadecimal and with the following symbols:

    - NNN: address
    - NN: 8-bit constant
    - N: 4-bit constant
    - X and Y: 4-bit register identifier
    - PC : Program Counter
    - I : 12bit register (For memory address).
    - VN: One of the 16 available variables. N may be 0 to F (hexadecimal).

<br>
 🔺35 Opcodes are provided below : 
 
&nbsp;

 <img width="853" height="1756" alt="Screenshot 2025-12-28 at 16-31-01 CHIP-8 - Wikipedia" src="https://github.com/user-attachments/assets/8ecd835e-586e-4f14-a426-2c22a165576e" />

 &nbsp;

 🔺**How to Run the project :**
<br>
   
 🔹 Method 1 : (Using Command Line) 
<br>
 - Go to the GitHub page of the repository.
 - Click on the green <> Code button.
 - copy the URL ending in .git.
 - Open your Terminal (Powershell or Windows CMD)
 - Run the Command: Type "git clone" followed by the URL copied earlier.
     
   **Ex. :** git clone https://github.com/mrborn2suffer/Chip-8-emulator.git 

- Copy paste the above command as it is in Terminal and hit Enter.
- This will create a folder in your current directory with all the project files.

<br>
   
🔹 Method 2 : (Using Github Desktop)
<br>
      
- Install and open GitHub Desktop.
- In the app go to File -> Clone Repository...
- Choose the URL option.
- Paste the repository URL into the field (from the green <> Code button on the repository).
- Choose the path where you want to save the file on your computer.
- Click clone.

<br>

🔺**OUTPUT WINDOW :** (For Pong game)
&nbsp;

   <img width="639" height="346" alt="Screenshot 2025-12-28 155629" src="https://github.com/user-attachments/assets/ba9c597a-6765-4e17-9fa8-0c5e03abade1" />
&nbsp;
   <br>

____________________________________________________________________________________________________________________________________________________________________________   
🗒️**NOTE :** For loading any other game/file:
simply download the .c8 file from the internet and add it to the project directory & replace the file name in the main.java class with the new file which you want to load.  

