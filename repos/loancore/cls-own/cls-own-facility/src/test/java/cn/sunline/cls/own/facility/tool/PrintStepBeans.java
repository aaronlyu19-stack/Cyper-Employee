//package cn.sunline.cls.own.facility.tool;
//
//public class PrintStepBeans {
//    public static final String FILE_NAME="FILE_NAME";
//    public static final String CLASS_PATH="cn.sunline.ppy.dictionary.exchange.fmp.";
//    public static final String ENTITY_CLASS_PATH="cn.sunline.fmp.infrastructure.shared.model.";
//    public static final String CLASS_NAME="CLASS_NAME";
//    public static final String COUNT="COUNT";
//    public static final String STEP_NAME_SUFFIX="STEP_NAME_SUFFIX";
//    public static final String READER_BEAN="<bean id=\"r"+COUNT+STEP_NAME_SUFFIX+"\" parent=\"absFileReader\" scope=\"step\">\n" +
//            "\t\t<description>"+FILE_NAME+"</description>\n" +
//            "\t\t<property name=\"detailClass\" value=\""+CLASS_PATH+CLASS_NAME+"\" />\n" +
//            "\t\t<property name=\"fileName\" value=\""+FILE_NAME+"\"/>\n" +
//            "\t</bean>";
//    public static final String PROCESSER_BEAN="<bean id=\"p"+COUNT+STEP_NAME_SUFFIX+"\" p:entityClassName=\""+ENTITY_CLASS_PATH+CLASS_NAME+"\" parent=\"absFileProcesser\" scope=\"step\"/>";
//    public static void main(String[] args) {
//        String classes=
//                "account_actv cn.sunline.ppy.dictionary.exchange.fmp.AccountActv\n" +
//                "loan_actv cn.sunline.ppy.dictionary.exchange.fmp.LoanActv\n" +
//                "loan_bill cn.sunline.ppy.dictionary.exchange.fmp.LoanBill\n" +
//                "repay_plan_actv cn.sunline.ppy.dictionary.exchange.fmp.RepayActvPlan\n" +
//                "repay_plan cn.sunline.ppy.dictionary.exchange.fmp.RepayPlan\n" +
//                "repay cn.sunline.ppy.dictionary.exchange.fmp.Repay\n" +
//                "repay_item cn.sunline.ppy.dictionary.exchange.fmp.RepayItem\n"+
//                "repay_item cn.sunline.ppy.dictionary.exchange.fmp.TxnGl";
//        String[] classesArr = classes.split("\n");
//        for (int i = 0; i < classesArr.length; i++) {
//            String[] split = classesArr[i].split("\\s");
//            String fileName = split[0];
//            String[] strs = split[1].split("\\.");
//            String className = strs[strs.length - 1];
//            String suffixName = "TrustFileLoad";
//            int COUNT_BEGIN=1101;
//
//            System.out.println(READER_BEAN.replaceAll(CLASS_NAME, className)
//                    .replaceAll(FILE_NAME, fileName)
//                    .replaceAll(COUNT, String.valueOf(COUNT_BEGIN+i))
//                    .replaceAll(STEP_NAME_SUFFIX, suffixName));
//            System.out.println(PROCESSER_BEAN.replaceAll(CLASS_NAME, className)
//                    .replaceAll(FILE_NAME, fileName)
//                    .replaceAll(COUNT, String.valueOf(COUNT_BEGIN+i))
//                    .replaceAll(STEP_NAME_SUFFIX, suffixName));
//        }
//
//    }
//}
