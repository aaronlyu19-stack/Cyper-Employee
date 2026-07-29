package cn.caijiajia.fundcore.util;

import cn.caijiajia.fundcore.bo.reconciliation.ArrayMappingParse;
import cn.caijiajia.fundcore.bo.reconciliation.aibank.AibankRepayFileBo;

public class ArrayMappingParseTest {

    public static void main(String[] args) {
        String str = "AIBANKDCPRE2021020100000015571|EP202101261000065|20210201025101951724977717791|1|167.64|0.58|0|0|168.22|1|0|20210201|20210201|1";
        String[] split = str.split("\\|");

        AibankRepayFileBo aibankRepayFileBo = ArrayMappingParse.arrayMappingBean(split, AibankRepayFileBo.class);


    }
}
