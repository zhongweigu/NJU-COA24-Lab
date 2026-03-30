package cpu.alu;

import util.DataType;
import util.Transformer;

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
        int carry = 0;
        StringBuilder result = new StringBuilder();

        StringBuilder srcStr = new StringBuilder(src.toString());
        StringBuilder destStr = new StringBuilder(dest.toString());

        for (int i = 31 ; i >= 0; i--){
            int srcBit = srcStr.charAt(i) - '0';
            int destBit = destStr.charAt(i) - '0';

            int sum = srcBit + destBit + carry;

            result.append(sum % 2);
            carry = sum / 2;
        }

        return new DataType(result.reverse().toString());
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
        StringBuilder srcStr = new StringBuilder(src.toString());

        for (int i = 0; i < 32; i++){
            srcStr.setCharAt(i, srcStr.charAt(i) == '0' ? '1' : '0');
        }

        return add(add(new DataType(srcStr.toString()),new DataType("00000000000000000000000000000001")), dest);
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

        int srcBit = Integer.parseInt(Transformer.binaryToInt(src.toString()));
        int destBit = Integer.parseInt(Transformer.binaryToInt(dest.toString()));
        int ACC = 0;
        int k = 0;
        StringBuilder result = new StringBuilder();


        for (int i = 0; i < 32; i++){
            switch (k-(srcBit & 1)){
                case 1:
                    ACC +=  destBit ;
                    break;
                case 0:
                    ACC += 0;
                    break;
                case -1:
                    ACC -= destBit ;
                    break;
            }
            k = (srcBit & 1);
            srcBit = srcBit >> 1;
            result.insert(0, ACC & 1);
            ACC = ACC >> 1;
        }


        return new DataType(result.toString());
    }

    DataType remainderReg;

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
        if(src.toString().equals("00000000000000000000000000000000")){
            throw new ArithmeticException("除数不能为0");
        }

        int divisorBit = Integer.parseInt(Transformer.binaryToInt(src.toString()));
        int dividendBit = Integer.parseInt(Transformer.binaryToInt(dest.toString()));
        if(dividendBit == 0){
            remainderReg = new DataType("00000000000000000000000000000000");
            return new DataType("00000000000000000000000000000000");
        }

        int R = 0;
        int Q = (int) Math.abs(dividendBit);
        int r;

        for (int i = 0; i < 32; i++) {
            R = (R << 1);
            R += (Q >> 31) & 1;
            r = R;
            Q = Q << 1;
            remainderReg = new DataType(Transformer.intToBinary(String.valueOf(R)));

            if((R >= 0 && divisorBit >= 0) || (R < 0 && divisorBit < 0)){
                R -= divisorBit;
            }else {
                R += divisorBit;
            }

            if((R==0) || (r > 0 && R > 0) || (r < 0 && R < 0)){
                Q = Q+1;
            }else {
                R = Integer.parseInt(Transformer.binaryToInt(remainderReg.toString()));
            }
        }


        if((dividendBit > 0 && divisorBit < 0) || (dividendBit < 0 && divisorBit > 0)){
            Q = -Q;
        }
        R = dividendBit - Q*divisorBit;

        remainderReg = new DataType(Transformer.intToBinary(String.valueOf(R)));
        return new DataType(Transformer.intToBinary(String.valueOf(Q)));
    }

}
