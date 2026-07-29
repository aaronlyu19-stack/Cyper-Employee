//package cn.sunline.cls.own.facility.tool;
//
//public class PrintJobBeans {
//    public static final int COUNT_LENGTH=8;
//    public static final String COUNT="COUNT";
//    public static final String COUNT_NEXT="COUNT_NEXT";
//    public static final String STEP_NAME_SUFFIX="STEP_NAME_SUFFIX";
//    public static final String JOB_BEAN="<batch:step parent=\"stepTemplate\" id=\"s"+COUNT+STEP_NAME_SUFFIX+"\" next=\"s"+COUNT_NEXT+STEP_NAME_SUFFIX+"\">\n" +
//            "\t<batch:partition partitioner=\"kbPartitioner\" aggregator=\"fileMergerAggregator\">\n" +
//            "\t\t<batch:handler grid-size=\"#{env['fileLoadGridSiz'] ?: 48}\"/>\n" +
//            "\t\t<batch:step parent=\"stepTemplate\">\n" +
//            "\t\t\t<batch:tasklet>\n" +
//            "\t\t\t\t<batch:chunk reader=\"r"+COUNT+STEP_NAME_SUFFIX+"\" processor=\"p"+COUNT+STEP_NAME_SUFFIX+"\" writer=\"commNullWriter\" commit-interval=\"#{env['commitInterval'] ?: 100}\" />\n" +
//            "\t\t\t</batch:tasklet>\n" +
//            "\t\t</batch:step>\n" +
//            "\t</batch:partition>\n" +
//            "</batch:step>";
//    public static void main(String[] args) {
//        String suffixName = "OwnFileLoad";
//        int COUNT_BEGIN=1201;
//        for (int i = COUNT_BEGIN; i < COUNT_BEGIN+COUNT_LENGTH; i++) {
//            String s = JOB_BEAN
//                    .replaceAll(COUNT_NEXT, String.valueOf(i + 1))
//                    .replaceAll(COUNT, String.valueOf(i))
//                    .replaceAll(STEP_NAME_SUFFIX, suffixName);
//            System.out.println(s);
//        }
//
//    }
//}
