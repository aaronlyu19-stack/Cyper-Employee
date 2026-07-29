package cn.caijiajia.accountingoperation.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

import static org.junit.Assert.*;

public class FlowplusRpcServiceTest {

    public static void main(String[] args) {
        int num = 123456;
        DecimalFormat df = new DecimalFormat("#0.00");
        System.out.println("bigDecimal.toString() = " + df.format(num/100));
        System.out.println("bigDecimal.toString() = " + df.format(1000000/100));
        System.out.println("bigDecimal.toString() = " + df.format(122220/100));
        System.out.println("bigDecimal.toString() = " + df.format(1/100));

        System.out.println("bigDecimal.toString() = " + df.format(10/100));
        System.out.println("bigDecimal.toString() s= " + df.format(0.1));
        System.out.println("bigDecimal.toString() = " + df.format(0/100));
        System.out.println("bigDecimal.toString() = " + df.format(99 / 100));
        System.out.println("false = " + formatToNumber(new BigDecimal(0.01)));
        System.out.println("false = " + formatToNumber(new BigDecimal(0.01)));
        System.out.println("false = " + formatToNumber(new BigDecimal(0.00)));
        System.out.println("false = " + formatToNumber(new BigDecimal(0)));
        System.out.println("false = " + formatToNumber(new BigDecimal(0.10)));
        BigDecimal target = new BigDecimal(1001231331).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
        System.out.println("target.toString() = " + target.toString());
        System.out.println("false = 1111sdfsdff:" + formatToNumber(target));
        System.out.println("false = " + formatToNumber(new BigDecimal(1)));
        System.out.println("false = " + formatToNumber(new BigDecimal(10)));
        System.out.println("false = " + formatToNumber(new BigDecimal(100)));
        System.out.println("false = " + formatToNumber(new BigDecimal(1000)));
        System.out.println("false = " + formatToNumber(new BigDecimal(10110)));

    }

    public static String formatToNumber(BigDecimal obj) {
        DecimalFormat df = new DecimalFormat("#,###.00");
        if(obj.compareTo(BigDecimal.ZERO)==0) {
            return "0.00";
        }else if(obj.compareTo(BigDecimal.ZERO)>0&&obj.compareTo(new BigDecimal(1))<0){
            return "0"+ df.format(obj);
        }else {
            return df.format(obj);
        }
    }
}