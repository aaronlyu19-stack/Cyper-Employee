package cn.caijiajia.accountingoperation.base;

public class UnitTestSignal {

    public static String signal="S";

    public static void  success(){
        signal="S";
    }

    public static void  fail(){
        signal="F";
    }

    public static void processing(){
        signal="P";
    }


    public static void partSuccess(){
        signal="P_S";
    }
    public static boolean isSuccess(){
        return "S".equals(signal);
    }

    public static boolean isFail(){
        return "F".equals(signal);
    }

    public static boolean isProcessing(){
        return "P".equals(signal);
    }

    public static boolean isPartSuccess(){
        return "P_S".equals(signal);
    }
}
