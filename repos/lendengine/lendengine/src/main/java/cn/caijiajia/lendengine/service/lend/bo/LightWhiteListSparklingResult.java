package cn.caijiajia.lendengine.service.lend.bo;

import lombok.Data;

import java.util.List;

/**
 * 轻资产路由白名单sparkling结果
 *
 * @author fuxiaofei
 * at 2022/9/13 3:40 下午
 */
@Data
public class LightWhiteListSparklingResult {

    /**
     * 白名单结果	必传	YES：是 NO：否
     */
    private String decisionResult;

    /**
     * 资方准入list
     */
    private List<String> bankNameList;

    /**
     * 拒绝码
     */
    private List<String> rejectNo;

    /**
     * 拒绝原因
     */
    private List<String> rejectReason;

}
