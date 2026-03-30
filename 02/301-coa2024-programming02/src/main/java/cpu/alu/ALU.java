package cpu.alu;

import util.DataType;
import util.Transformer;

import javax.print.DocFlavor;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Arithmetic Logic Unit
 * ALU封装类
 */
public class ALU {

    /**
     * 返回两个二进制整数的和
     * dest + src
     *
     * @param src  32-bits
     * @param dest 32-bits
     * @return 32-bits
     */
    public DataType add(DataType src, DataType dest) {
        // TODO
        StringBuilder ans = new StringBuilder();
        int carry = 0;
        int bit = 0;
        int X,Y;
        for (int i = 31 ; i >= 0 ; i--) {
            X = Integer.parseInt(String.valueOf(dest.toString().charAt(i)));
            Y = Integer.parseInt(String.valueOf(src.toString().charAt(i)));

            bit = (X+Y+carry) % 2;
            carry = (X+Y+carry) / 2;
            ans.append(bit);
        }
        ans = ans.reverse();
        return new DataType(ans.toString());
    }

    /**
     * 返回两个二进制整数的差
     * dest - src
     *
     * @param src  32-bits
     * @param dest 32-bits
     * @return 32-bits
     */
    public DataType sub(DataType src, DataType dest) {
        // TODO
        char[] srcBits = src.toString().toCharArray();
        StringBuilder temp = new StringBuilder();
        for (int i = 0 ; i < 32 ; i++){
            temp.append((srcBits[i] == '0') ? "1":"0");
        }
        DataType Temp = new DataType(temp.toString());
        DataType ONE = new DataType("00000000000000000000000000000001");
        DataType newSrc = add(Temp,ONE);
        return add(newSrc, dest);
    }

    /**
     * 返回两个二进制整数的乘积(结果低位截取后32位)
     * dest * src
     *
     * @param src  32-bits
     * @param dest 32-bits
     * @return 32-bits
     */
    public DataType mul(DataType src, DataType dest) {
        // TODO

        String a = src.toString();
        String b = dest.toString();

        String product = "00000000000000000000000000000000" + a;
        int Y1 = 0;
        int Y2 = Integer.parseInt(String.valueOf(product.charAt(63)));
        for (int i = 0 ; i < 32 ; i++){
            switch (Y1 - Y2){
                case 1:
                    product = add(new DataType(product.substring(0,32)),dest).toString() + product.substring(32);
                    break;
                case -1:
                    product = sub(dest,new DataType(product.substring(0,32))).toString() + product.substring(32);
            }
            product = product.charAt(0) + product.substring(0,63);
            Y1 = Y2;
            Y2 = Integer.parseInt(String.valueOf(product.charAt(63)));
        }

        return new DataType(product.substring(32));
    }

    DataType remainderReg;
    DataType ZERO = new DataType("00000000000000000000000000000000");

    /**
     * 返回两个二进制整数的除法结果
     * dest ÷ src
     *
     * @param src  32-bits
     * @param dest 32-bits
     * @return 32-bits
     */
    public DataType div(DataType src, DataType dest) {
        // TODO

        if(Objects.equals(src.toString(), "00000000000000000000000000000000")){
            throw new ArithmeticException();
        }
        if(Objects.equals(dest.toString(), "00000000000000000000000000000000")){
            remainderReg = ZERO;
            return ZERO;
        }
        if(Objects.equals(dest.toString(), "10000000000000000000000000000000") && src.toString() == "11111111111111111111111111111111"){
            return ZERO;
        }

        int destSign = dest.toString().charAt(0) == '0'?0:1;
        int srcSign = src.toString().charAt(0) == '0'?0:1;
        String product = dest.toString();
        for (int i = 0 ; i < 32 ; i++){
            product = dest.toString().charAt(0) + product;
        }


        if(destSign == srcSign){
            product = sub(src,new DataType(product.substring(0,32))).toString() + product.substring(32);
        }else {
            product = add(src,new DataType(product.substring(0,32))).toString() + product.substring(32);
        }

        StringBuilder q  = new StringBuilder();
        for (int i = 0 ; i < 32 ; i++){
            if(product.charAt(0) == src.toString().charAt(0)){
                q.append("1");
                product = product.substring(1) + "0";
                product = sub(src,new DataType(product.substring(0,32))).toString() + product.substring(32);
            }else {
                q.append("0");
                product = product.substring(1) + "0";
                product = add(src,new DataType(product.substring(0,32))).toString() + product.substring(32);
            }
        }

        String Q = q.toString();
        if(product.charAt(0) == src.toString().charAt(0)){
            Q = Q.substring(1) + "1";
        }else {
            Q = Q.substring(1) + "0";
        }
        if(Q.charAt(0) == '1'){
            Q = add(new DataType(Q), new DataType("00000000000000000000000000000001")).toString();
        }

        String r = product.substring(0,32);
        if(r.charAt(0) != dest.toString().charAt(0)){
            if(dest.toString().charAt(0) == src.toString().charAt(0)){
                r = add(new DataType(r), src).toString();
            }else {
                r = sub(src, new DataType(r)).toString();
            }
        }

        if(Objects.equals(r, src.toString())){
            remainderReg = ZERO;
            Q = add(new DataType(Q), new DataType("00000000000000000000000000000001")).toString();
            return new DataType(Q);
        }else if(ZERO.toString().equals(add(src, new DataType(r)).toString()) ){
            remainderReg = ZERO;
            Q = sub(new DataType("00000000000000000000000000000001"), new DataType(Q)).toString();
            return new DataType(Q);
        }
        remainderReg = new DataType(r);
        return new DataType(Q);
    }

}
