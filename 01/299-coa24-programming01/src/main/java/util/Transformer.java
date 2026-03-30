package util;

public class Transformer {

    public static String intToBinary(String numStr) {
        // TODO:
        int value = Integer.parseInt(numStr);

        StringBuilder s = new StringBuilder(Integer.toBinaryString(value));

        if(s.length() < 32 && value >= 0) {
            for(int i = s.length(); i < 32; i++) {
                s.insert(0, "0");
            }
        }else if(s.length() < 32){
            for(int i = s.length(); i < 32; i++) {
                s.insert(0, "1");
            }
        }

        return s.toString();
    }

    public static String binaryToInt(String binStr) {
        // TODO:

        StringBuilder s = new StringBuilder(binStr);

        if (s.charAt(0) == '1') {
            StringBuilder invertedBin = new StringBuilder();
            for (int i = 1; i < binStr.length(); i++) {
                invertedBin.append(binStr.charAt(i) == '0' ? '1' : '0');
            }
            long NUM = Long.parseLong(invertedBin.toString(), 2);
            NUM++;
            return -((int) NUM) + "";
        }
        return Integer.parseInt(binStr, 2) + "";
    }

    public static String decimalToNBCD(String decimalStr) {
        // TODO:

        StringBuilder s = new StringBuilder();
        int num = Integer.parseInt(decimalStr);
        if(num >= 0){
            s.append("1100");
        }else {
            s.append("1101");
        }

        StringBuilder Numstr = new StringBuilder(Integer.toString(Math.abs(num)));

        while (Numstr.length() < 7){
            Numstr.insert(0, "0");
        }

        for (int i = 0; i < Numstr.length(); i++) {
            int value = Integer.parseInt(Numstr.charAt(i)+"");

            StringBuilder binaryStringBuilder = new StringBuilder();

            for (int j= 3; j >= 0; j--) {
                int mask = 1 << j;
                binaryStringBuilder.append((value & mask) == 0 ? '0' : '1');
            }

            s.append(binaryStringBuilder);
        }

        return s.toString();
    }

    public static String NBCDToDecimal(String NBCDStr) {
        // TODO:

        int res = 0;
        for (int i = NBCDStr.length()-1, count = 0; i >=7; i=i-4, count++) {
            int val = 0;
            for(int j = 0; j < 4; j++) {
                val += (int) (Math.pow(2, j) * Integer.parseInt(NBCDStr.charAt(i-j)+""));
            }
            res += (int) (val *Math.pow(10, count));
        }

        if(NBCDStr.charAt(3) == '1'){
            res = -res;
        }

        return Integer.toString(res);
    }

    public static String floatToBinary(String floatStr) {

        float num = Float.parseFloat(floatStr);

        if(num == 0.0) return "00000000000000000000000000000000";
        else if(num == -0.0) return "10000000000000000000000000000000";
        else if(num >= Math.pow(2,128)) return "+Inf";
        else if(num <= -1 * Math.pow(2,128)) return "-Inf";


        StringBuilder floatStrBuilder = new StringBuilder();

        int sign = num > 0 ? 0 : 1;
        floatStrBuilder.append(sign == 0 ? "0" : "1");

        num = Math.abs(num);

        //非规格化数
        if(num > 0.0 && num < Math.pow(2,-126))
        {
            floatStrBuilder.append("00000000");
            num *= Math.pow(2,126);
            floatStrBuilder.append(mantissaToBinary(num));
            return floatStrBuilder.toString();
        }

        //规格化数
        for(int i = -126; i <= 127; i++)
        {
            if(num >= Math.pow(2,i) && num < Math.pow(2,i+1))
            {
                int exp = i + 127;
                floatStrBuilder.append(intToBinary(Integer.toString(exp)).substring(24));
                num *= Math.pow(2,-1 * i);
                floatStrBuilder.append(mantissaToBinary(num-1));
                return floatStrBuilder.toString();
            }
        }
        return null;
    }

    public static String mantissaToBinary(float num)
    {
        StringBuilder res = new StringBuilder();
        while(num != 0.0)
        {
            num *= 2;
            if(num >= 1)
            {
                res.append('1');
                num -= 1;
            }
            else res.append('0');
        }
        while(res.length() < 23) res.append("0");
        return res.toString();
    }


    public static String binaryToFloat(String binStr) {
        char sign = binStr.charAt(0);
        StringBuilder exp = new StringBuilder(binStr.substring(1,9));
        String mantissa = binStr.substring(9);

        exp.insert(0, "000000000000000000000000");
        int exponent = Integer.parseInt(binaryToInt(exp.toString()));

        if(exponent == 0) {
            exponent = -126;
        }else if(exponent != 255) {
            exponent -= 127;
        }

        float m = exponent == -126 ? 0 : 1;
        for (int i = 0; i < mantissa.length(); i++) {
            if (mantissa.charAt(i) == '1') {
                m += Math.pow(2, -(i + 1));
            }
        }

        if(exponent == 255 && Integer.parseInt(mantissa) == 0) return sign == '1' ? "-Inf" : "+Inf";
        else if(exponent == 255 && Integer.parseInt(mantissa) != 0) return "NaN";

        float value = (float) (Math.pow(-1, sign == '1' ? 1 : 0) * m * Math.pow(2, exponent));

        return Float.toString(value);
    }



}
