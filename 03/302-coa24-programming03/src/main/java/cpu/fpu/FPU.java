package cpu.fpu;

import cpu.alu.ALU;
import util.BinaryIntegers;
import util.DataType;
import util.IEEE754Float;
import util.Transformer;


import java.util.Collections;
import java.util.Objects;

import static util.Transformer.oneAdder;
import static util.Transformer.negation;

/**
 * floating point unit
 * 执行浮点运算的抽象单元
 * 浮点数精度：使用3位保护位进行计算
 */
public class FPU {

    final int eLength = 8;
    final int sLength = 23;
    final int gLength = 3;


    private final String[][] addCorner = new String[][]{
            {IEEE754Float.P_ZERO, IEEE754Float.P_ZERO, IEEE754Float.P_ZERO},
            {IEEE754Float.N_ZERO, IEEE754Float.P_ZERO, IEEE754Float.P_ZERO},
            {IEEE754Float.P_ZERO, IEEE754Float.N_ZERO, IEEE754Float.P_ZERO},
            {IEEE754Float.N_ZERO, IEEE754Float.N_ZERO, IEEE754Float.N_ZERO},
            {IEEE754Float.P_INF, IEEE754Float.N_INF, IEEE754Float.NaN},
            {IEEE754Float.N_INF, IEEE754Float.P_INF, IEEE754Float.NaN}
    };

    private final String[][] subCorner = new String[][]{
            {IEEE754Float.P_ZERO, IEEE754Float.P_ZERO, IEEE754Float.P_ZERO},
            {IEEE754Float.N_ZERO, IEEE754Float.P_ZERO, IEEE754Float.N_ZERO},
            {IEEE754Float.P_ZERO, IEEE754Float.N_ZERO, IEEE754Float.P_ZERO},
            {IEEE754Float.N_ZERO, IEEE754Float.N_ZERO, IEEE754Float.P_ZERO},
            {IEEE754Float.P_INF, IEEE754Float.P_INF, IEEE754Float.NaN},
            {IEEE754Float.N_INF, IEEE754Float.N_INF, IEEE754Float.NaN}
    };

    private final String[][] mulCorner = new String[][]{
            {IEEE754Float.P_ZERO, IEEE754Float.N_ZERO, IEEE754Float.N_ZERO},
            {IEEE754Float.N_ZERO, IEEE754Float.P_ZERO, IEEE754Float.N_ZERO},
            {IEEE754Float.P_ZERO, IEEE754Float.P_ZERO, IEEE754Float.P_ZERO},
            {IEEE754Float.N_ZERO, IEEE754Float.N_ZERO, IEEE754Float.P_ZERO},
            {IEEE754Float.P_ZERO, IEEE754Float.P_INF, IEEE754Float.NaN},
            {IEEE754Float.P_ZERO, IEEE754Float.N_INF, IEEE754Float.NaN},
            {IEEE754Float.N_ZERO, IEEE754Float.P_INF, IEEE754Float.NaN},
            {IEEE754Float.N_ZERO, IEEE754Float.N_INF, IEEE754Float.NaN},
            {IEEE754Float.P_INF, IEEE754Float.P_ZERO, IEEE754Float.NaN},
            {IEEE754Float.P_INF, IEEE754Float.N_ZERO, IEEE754Float.NaN},
            {IEEE754Float.N_INF, IEEE754Float.P_ZERO, IEEE754Float.NaN},
            {IEEE754Float.N_INF, IEEE754Float.N_ZERO, IEEE754Float.NaN}
    };

    private final String[][] divCorner = new String[][]{
            {IEEE754Float.P_ZERO, IEEE754Float.P_ZERO, IEEE754Float.NaN},
            {IEEE754Float.N_ZERO, IEEE754Float.N_ZERO, IEEE754Float.NaN},
            {IEEE754Float.P_ZERO, IEEE754Float.N_ZERO, IEEE754Float.NaN},
            {IEEE754Float.N_ZERO, IEEE754Float.P_ZERO, IEEE754Float.NaN},
            {IEEE754Float.P_INF, IEEE754Float.P_INF, IEEE754Float.NaN},
            {IEEE754Float.N_INF, IEEE754Float.N_INF, IEEE754Float.NaN},
            {IEEE754Float.P_INF, IEEE754Float.N_INF, IEEE754Float.NaN},
            {IEEE754Float.N_INF, IEEE754Float.P_INF, IEEE754Float.NaN},
    };

    //dest + src
    public DataType add(DataType src, DataType dest) {
        String a = src.toString();
        String b = dest.toString();
        if(a.matches(IEEE754Float.NaN_Regular) || b.matches(IEEE754Float.NaN_Regular)){
            return new DataType(IEEE754Float.NaN);
        }
        String cornerCondition = cornerCheck(addCorner, a, b);
        if(cornerCondition != null) return new DataType(cornerCondition);

        return addition(a,b);

    }

    private DataType addition(String a , String b){
        if(a.equals(IEEE754Float.P_ZERO) ||a.equals(IEEE754Float.N_ZERO) ){
            return new DataType(b);
        }else if(b.equals(IEEE754Float.P_ZERO) ||b.equals(IEEE754Float.N_ZERO)){
            return new DataType(a);
        }

        int Aexp = Integer.parseInt(Transformer.binaryToInt("000000000000000000000000"+a.substring(1,9)));
        int Bexp = Integer.parseInt(Transformer.binaryToInt("000000000000000000000000"+b.substring(1,9)));
        String Asign = String.valueOf(a.charAt(0));
        String Bsign = String.valueOf(b.charAt(0));
        String Ma = a.substring(9);
        String Mb = b.substring(9);
        char Ha = '1';
        char Hb = '1';

        if(Aexp == 255){
            return new DataType(a);
        }else if(Bexp == 255){
            return new DataType(b);
        }
        if(Aexp == 0){
            Aexp ++;
            Ha = '0';
        }
        if(Bexp == 0){
            Bexp ++;
            Hb = '0';
        }

        String SigA = Ha + Ma + "000";
        String SigB = Hb + Mb + "000";

        int RealExp = Aexp;
        if(Aexp != Bexp){
            if(Aexp > Bexp){
                SigB = rightShift(SigB, Aexp-Bexp);
            }else {
                SigA = rightShift(SigA, Bexp-Aexp);
                RealExp = Bexp;
            }
        }


        String sum = adder(Asign,Bsign,SigA,SigB);// 溢出 + 符号 + Sig 29位
        char RealSign = sum.charAt(1);
        String RealSig = sum.substring(2);
        char overflow = sum.charAt(0);



        if(overflow == '1'){
            RealSig = "1" + RealSig.substring(0,26);
            RealExp ++;
            if(RealExp >= 255){
                return new DataType(RealSign + "1111111100000000000000000000000");
            }
        }

        if (allZero(RealSig)) {
            StringBuilder answer = new StringBuilder();
            for (int i = 0; i < eLength + sLength + 1; i++) answer.append("0");
            return new DataType(answer.toString());
        }

        while (RealSig.charAt(0)!='1' && RealExp > 0){
            RealSig = RealSig.substring(1, 27) + "0";
            RealExp--;
        }
        if(RealExp == 0){
            RealSig = rightShift(RealSig,1);
        }

        StringBuilder E = new StringBuilder(Integer.toBinaryString(RealExp));
        int len = E.length();
        for (int i = 0; i< 8-len;i++) E.insert(0,"0");
        String res = round(RealSign,E.toString(),RealSig);
        return new DataType(res);
    }

    private String adder(String Asign, String Bsign, String SigA, String SigB){
        ALU alu = new ALU();
        if(allZero(SigA)) return "0" + Bsign + SigB;
        if(allZero(SigB)) return "0" + Asign + SigA;
        if(Asign.equals( Bsign)){
            String temp = alu.add(new DataType("00000" + SigA),new DataType("00000" + SigB)).toString().substring(4);
            return temp.charAt(0) + Asign + temp.substring(1);
        }
        SigB = oneAdder(negation(SigB)).substring(1);
        String temp = alu.add(new DataType("00000" + SigA),new DataType("00000" + SigB)).toString().substring(4);
        if(temp.charAt(0) == '1') return "0" +Asign+ temp.substring(1);
        return "0" + Bsign +oneAdder(negation(temp.substring(1))).substring(1);
    }

    public boolean allZero(String string) {
        for (char c : string.toCharArray()) {
            if (c != '0') return false;
        }
        return true;
    }

    //dest - src
    public DataType sub(DataType src, DataType dest) {
        String a = src.toString();
        String b = dest.toString();
        if(a.matches(IEEE754Float.NaN_Regular) || b.matches(IEEE754Float.NaN_Regular)){
            return new DataType(IEEE754Float.NaN);
        }
        String cornerCondition = cornerCheck(subCorner, a, b);
        if(cornerCondition != null) return new DataType(cornerCondition);


        String s = src.toString();
        s = negation(String.valueOf(s.charAt(0))) + s.substring(1);
        return addition(s,dest.toString());
    }

    //dest * src
    public DataType mul(DataType src, DataType dest) {
        String a = src.toString();
        String b = dest.toString();
        if(a.matches(IEEE754Float.NaN_Regular) || b.matches(IEEE754Float.NaN_Regular)){
            return new DataType(IEEE754Float.NaN);
        }
        String cornerCondition = cornerCheck(mulCorner, a, b);
        if(cornerCondition != null) return new DataType(cornerCondition);

        if(a == IEEE754Float.P_INF || a == IEEE754Float.N_INF){
            return src;
        }else if(b == IEEE754Float.P_INF || b == IEEE754Float.N_INF){
            return dest;
        }


        int Aexp = Integer.parseInt(Transformer.binaryToInt("000000000000000000000000"+a.substring(1,9)));
        int Bexp = Integer.parseInt(Transformer.binaryToInt("000000000000000000000000"+b.substring(1,9)));

        char Asign = a.charAt(0);
        char Bsign = b.charAt(0);

        String RealSign = (Asign == Bsign) ? "0":"1";

        String Ma = a.substring(9);
        String Mb = b.substring(9);
        char Ha = '1';
        char Hb = '1';

        if(Aexp == 255){
            return new DataType(RealSign + a.substring(1));
        }else if(Bexp == 255){
            return new DataType(RealSign + b.substring(1));
        }
        if(Aexp == 0){
            Aexp ++;
            Ha = '0';
        }
        if(Bexp == 0){
            Bexp ++;
            Hb = '0';
        }

        int RealExp = Aexp + Bexp - 127;
        String SigA = Ha + Ma + "000";
        String SigB = Hb + Mb + "000";

        String product = "000000000000000000000000000" + SigB;
        for (int i=0;i<27;i++){
            char carry = '0';
            if(product.charAt(53) == '1'){
                String temp = carry_adder(product.substring(0,27), SigA);
                product = temp.substring(1) + product.substring(27);
                carry = temp.charAt(0);
            }
            product = carry + product.substring(0,53);
        }
        RealExp++;
        int exp = RealExp;
        String sig = product;
        char sign = RealSign.charAt(0);

        while(sig.charAt(0)!='1'&&exp>0){
            exp--;
            sig=sig.substring(1)+"0";
        }
        while(!sig.equals(String.join("",Collections.nCopies(23,"0")))&&exp<0){
            exp++;
            sig = rightShift(sig,1);
        }
        if(exp>=255){
            return new DataType(""+sign+"11111111"+String.join("",Collections.nCopies(23,"0")));
        }
        if(exp<0){
            return new DataType(sign=='0'?IEEE754Float.N_ZERO:IEEE754Float.P_ZERO);
        }
        if(exp==0){
            sig = rightShift(sig,1);
        }
        return new DataType(round(sign, Transformer.intToBinary(Integer.toString(exp)).substring(32-8),sig));

    }

    private String carry_adder(String a,String b){
        int carry = 0;
        int len = a.length();
        StringBuilder res = new StringBuilder();
        for (int i=len-1;i>=0;i--){
            int X = Integer.parseInt(a.substring(i,i+1));
            int Y = Integer.parseInt(b.substring(i,i+1));

            res.append((X+Y+carry) % 2);
            carry = (X+Y+carry) / 2;
        }
        return carry + res.reverse().toString();
    }

    //dest / src
    public DataType div(DataType src, DataType dest) {
        String a = src.toString();
        String b = dest.toString();
        if(a.matches(IEEE754Float.NaN_Regular) || b.matches(IEEE754Float.NaN_Regular)){
            return new DataType(IEEE754Float.NaN);
        }
        String cornerCondition = cornerCheck(divCorner, a, b);
        if(cornerCondition != null) return new DataType(cornerCondition);

        if(a.equals(IEEE754Float.P_ZERO) || a.equals(IEEE754Float.N_ZERO)){
            throw new ArithmeticException();
        }

        if(a.equals(IEEE754Float.P_INF) || a.equals(IEEE754Float.N_INF)){
            return src;
        }else if(b.equals(IEEE754Float.P_INF) || b.equals(IEEE754Float.N_INF)){
            return dest;
        }


        int Aexp = Integer.parseInt(Transformer.binaryToInt("000000000000000000000000"+a.substring(1,9)));
        int Bexp = Integer.parseInt(Transformer.binaryToInt("000000000000000000000000"+b.substring(1,9)));

        char Asign = a.charAt(0);
        char Bsign = b.charAt(0);

        String RealSign = (Asign == Bsign) ? "0":"1";

        String Ma = a.substring(9);
        String Mb = b.substring(9);
        char Ha = '1';
        char Hb = '1';

        if(Aexp == 255){
            return new DataType(RealSign + a.substring(1));
        }else if(Bexp == 255){
            return new DataType(RealSign + b.substring(1));
        }
        if(Aexp == 0){
            Aexp ++;
            Ha = '0';
        }
        if(Bexp == 0){
            Bexp ++;
            Hb = '0';
        }

        int RealExp = Bexp - Aexp +127;
        String SigA = Ha + Ma + "000";
        String SigB = Hb + Mb + "000";

        String product = SigB  + "000000000000000000000000000";

        for (int i=0;i<27;i++){
            String Y = oneAdder(negation(SigA)).substring(1);
            String temp = carry_adder(product.substring(0,27),Y).substring(1);
            if(temp.charAt(0) == '1'){
                product = product.substring(1) + "0";
            }else {
                product = temp.substring(1) + product.substring(27);
                product = product + "1";
            }
        }
        int exp = RealExp;
        String sig = product.substring(27);
        char sign = RealSign.charAt(0);

        while(sig.charAt(0)!='1'&&exp>0){
            exp--;
            sig=sig.substring(1)+"0";
        }
        while(!sig.equals(String.join("",Collections.nCopies(23,"0")))&&exp<0){
            exp++;
            sig = rightShift(sig,1);
        }
        if(exp>=255){
            return new DataType(""+sign+"11111111"+String.join("",Collections.nCopies(23,"0")));
        }
        if(exp<0){
            return new DataType(sign=='0'?IEEE754Float.N_ZERO:IEEE754Float.P_ZERO);
        }
        if(exp==0){
            sig = rightShift(sig,1);
        }
        return new DataType(round(sign, Transformer.intToBinary(Integer.toString(exp)).substring(32-8),sig));
    }


    public DataType Corner(String a, String b, String[][] corner) {
        String check = cornerCheck(corner, a, b);
        if (check != null) return new DataType(check);
        if (a.matches(IEEE754Float.NaN_Regular) || b.matches(IEEE754Float.NaN_Regular)) {
            return new DataType(IEEE754Float.NaN);
        }
        return null;
    }

    private String cornerCheck(String[][] cornerMatrix, String oprA, String oprB) {
        for (String[] matrix : cornerMatrix) {
            if (oprA.equals(matrix[0]) && oprB.equals(matrix[1])) {
                return matrix[2];
            }
        }
        return null;
    }

    private String rightShift(String operand, int n) {
        StringBuilder result = new StringBuilder(operand);  //保证位数不变
        boolean sticky = false;
        for (int i = 0; i < n; i++) {
            sticky = sticky || result.toString().endsWith("1");
            result.insert(0, "0");
            result.deleteCharAt(result.length() - 1);
        }
        if (sticky) {
            result.replace(operand.length() - 1, operand.length(), "1");
        }
        return result.substring(0, operand.length());
    }

    /**
     * 对GRS保护位进行舍入
     *
     * @param sign    符号位
     * @param exp     阶码
     * @param sig_grs 带隐藏位和保护位的尾数
     * @return 舍入后的结果
     */
    private String round(char sign, String exp, String sig_grs) {
        int grs = Integer.parseInt(sig_grs.substring(24, 27), 2);
        if ((sig_grs.substring(27).contains("1")) && (grs % 2 == 0)) {
            grs++;
        }
        String sig = sig_grs.substring(0, 24); // 隐藏位+23位
        if (grs > 4 || (grs == 4 && sig.endsWith("1"))) {
            sig = oneAdder(sig);
            if (sig.charAt(0) == '1') {
                exp = oneAdder(exp).substring(1);
                sig = sig.substring(1);
            }
        }

        if (Integer.parseInt(sig.substring(0, sig.length() - 23), 2) > 1) {
            sig = rightShift(sig, 1);
            exp = oneAdder(exp).substring(1);
        }
        if (exp.equals("11111111")) {
            return sign == '0' ? IEEE754Float.P_INF : IEEE754Float.N_INF;
        }

        return sign + exp + sig.substring(sig.length() - 23);
    }

}
