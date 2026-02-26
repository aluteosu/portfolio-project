package components.tinyvm;
// vim: sw=4 ts=4 sts=4 et

import java.util.Scanner;

// this is NOT good code

// .CHECKSTYLE:OFF stmts not working for some reason.
// added empty javadoc comments so that i can see what i'm doing.......

/***/
final class TinyVmEx {
    /***/
    private TinyVmEx() {
    }

    /** A single instruction for this VM. */
    // in any other language i'd use an enum for this, but fielded enums don't
    //   meaningfully exist in java & in my experience my code quality generally
    //   suffers when using them
    // Accidentally copied only parts 1 and 3 of an older ISA I made, so some
    //   really important stuff like bitshifting and incrementing/decrementing
    //   is missing. Will be fixed in final version
    abstract class Instr {
        /** Stop. */
        public static final short HCF = 0x0000;
        /** Jump to the address stored in ra. Unary */
        public static final short JMP = 0x0001;
        /** Jump to the address in ra if rb is 0. Binary */
        public static final short JEZ = 0x0002;
        /** Jump to the address in ra if rb is not 0. Binary */
        public static final short JNZ = 0x0003;
        /** Bit NOT. ra = ~ra Unary */
        public static final short NOT = 0x0004;
        /** Bit AND. ra = ra & rb. Binary */
        public static final short AND = 0x0005;
        /** Bit OR. ra = ra | rb. Binary */
        public static final short ORR = 0x0006;
        /** Bit XOR. ra = ra ^ rb. Binary */
        public static final short XOR = 0x0007;
        /** Copy rb to ra. Binary */
        public static final short MRR = 0x0008;
        /** Copy from a register to a memory address. Binary */
        public static final short MRM = 0x0009;
        /** Copy from memory address to a register. Binary */
        public static final short MMR = 0x000a;
        /** Copy a literal value to a register. Binary */
        public static final short LIT = 0x000b;
        /** Negate. ra = -ra. Unary */
        public static final short NEG = 0x000c;
        /** Arithmetic sum. ra = ra + rb. Binary */
        public static final short ADD = 0x000d;
        /** Arithmetic product. ra = ra * rb. Binary */
        public static final short MUL = 0x000e;
        /** Integer division. ra = ra / rb. Binary */
        public static final short DIV = 0x000f;
    }

    /** Register addresses. */
    abstract class Reg {
        /** GP. */
        public static final short R0 = 0;
        /** GP. */
        public static final short R1 = 1;
        /** GP. */
        public static final short R2 = 2;
        /** GP. */
        public static final short R3 = 3;
        /** GP. */
        public static final short R4 = 4;
        /** GP. */
        public static final short R5 = 5;
        /** Program counter. */
        public static final short PC = 5;
    }

    /***/
    static class TinyVm {
        // i'm too lazy to write setters and getters right now :(
        /***/
        byte[] data; // little endian
        /***/
        short[] prog; // not sure about program tape inner type
        /***/
        short[] regs;

        /***/
        TinyVm() {
            this.data = new byte[65536];
            this.prog = new short[65536];
            this.regs = new short[6];
        }

        /***/
        TinyVm program(short[] prog) {
            // check out cosmopolitan libc's SSE memcpy(3) for why this irks me
            for (int i = 0; i < prog.length; i++) {
                this.prog[i] = prog[i];
            }
            this.regs[Reg.PC] = 0x0;
            return this;
        }

        /** @return */
        private short progNext() {
            return this.prog[this.regs[Reg.PC]++];
        }

        /** @return whether to continue execution? */
        boolean step() {
            // i always forget that java `switch` does not establish a new
            //   lexical scope in each `case` because Lord Oracle wants you to
            //   break them into methods and allocate an extra stack frame for
            //   no reason. however, i don't have time for this! so i will use
            //   uniquely named variables. Fight Me
            switch (this.progNext()) {

                case (Instr.HCF):
                    return false;

                case (Instr.JMP):
                    this.regs[Reg.PC] = this.progNext();
                    return true;

                case (Instr.JEZ):
                    if (this.regs[this.progNext()] == 0) {
                        this.regs[Reg.PC] = this.regs[this.progNext()];
                    }
                    return true;

                case (Instr.JNZ):
                    if (this.regs[this.progNext()] == 0) {
                        this.regs[Reg.PC] = this.regs[this.progNext()];
                    }
                    return true;

                case (Instr.NOT):
                    short raNot = this.progNext();
                    this.regs[raNot] = (short) ~this.regs[raNot]; // i uh? wat?
                    return true;

                case (Instr.AND):
                    short andRa = this.progNext();
                    this.regs[andRa] &= this.regs[this.progNext()];
                    return true;

                case (Instr.ORR):
                    short orrRa = this.progNext();
                    this.regs[orrRa] |= this.regs[this.progNext()];
                    return true;

                case (Instr.XOR):
                    short xorRa = this.progNext();
                    this.regs[xorRa] ^= this.regs[this.progNext()];
                    return true;

                case (Instr.MRR):
                    short mrrRa = this.progNext();
                    this.regs[mrrRa] = this.regs[this.progNext()];
                    return true;

                case (Instr.MRM):
                    short mrmMa = this.progNext();
                    short mrmRa = this.progNext();
                    this.data[mrmMa] = (byte) this.regs[mrmRa];
                    this.data[mrmMa + 1] = (byte) (this.regs[mrmRa] >> 8);
                    return true;

                case (Instr.MMR):
                    short mmrMa = this.progNext();
                    short mmrRa = this.progNext();
                    this.regs[mmrRa] = (short) (this.data[mmrMa]
                            & (this.data[mmrMa] << 8));
                    return true;

                case (Instr.LIT):
                    short litRa = this.progNext();
                    this.regs[litRa] = this.progNext();
                    return true;

                case (Instr.NEG):
                    this.regs[this.progNext()] *= -1;
                    return true;

                case (Instr.ADD):
                    short addRa = this.progNext();
                    this.regs[addRa] += this.regs[this.progNext()];
                    return true;

                case (Instr.MUL):
                    short mulRa = this.progNext();
                    this.regs[mulRa] *= this.regs[this.progNext()];
                    return true;

                case (Instr.DIV):
                    short divRa = this.progNext();
                    this.regs[divRa] /= this.regs[this.progNext()];
                    return true;

                default:
                    assert false : "instr not implemented"; // ..
                    return false; // unreach, but javac not smart enough to know
            }
        }
    }

    /** @param args */
    public static void main(String[] args) {
        TinyVm vm = new TinyVm();

        // can you figure out what this does?
        // (jump offsets are in words, not bytes)
        short[] prog = { Instr.LIT, Reg.R1, 0x1, Instr.ADD, Reg.R0, Reg.R1,
                Instr.ADD, Reg.R1, Reg.R0, Instr.JMP, 0x0003 };
        vm.program(prog);

        System.out.println(vm.prog[0]);

        // i feel like using Scanner smells like chatgpt but i dont hcave access
        //   to OSU components right nowb ecause i don't want to fix my vscode
        Scanner scn = new Scanner(System.in);

        while (scn.nextLine().length() == 0) {
            boolean res = vm.step();
            System.out.println(String.format("R %04x %04x %04x %04x %04x %04x",
                    vm.regs[Reg.R0], vm.regs[Reg.R1], vm.regs[Reg.R2],
                    vm.regs[Reg.R3], vm.regs[Reg.R4], vm.regs[Reg.PC]));
            if (!res) {
                System.out.println("Stop");
                return;
            }
        }
    }
}
