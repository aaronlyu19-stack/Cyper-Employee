package cn.caijiajia.accountingoperation.bo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author maxinyu
 * @description:
 * @date 2023-04-24 16:29
 */
@Data
public class BizFlowVersionUpGrayConfigBo {

    /**
     * 流程key
     */
    private String bizKey;

    /**
     * 0-关，1-开
     */
    private boolean openSwitch = false;

    /**
     * 灰度uid删除
     */
    private List<String> grayUidList = new ArrayList<>();

    /**
     * 灰度uid前缀名单
     */
    private List<String> grayUidPrefixList = new ArrayList<>();

    boolean printLogFlag = true;


}
