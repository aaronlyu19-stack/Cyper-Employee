package cn.caijiajia.lendengine.common.constant;

/**
 * 担保模式
 *
 * @author 付晓飞
 * @date 2023/9/18 2:03 下午
 */
public enum FundGuaranteeModel {

    INDEPENDENT("独立担保"),
    UNION("联合担保"),
    UNSECURED("无担保"),
    ;

    FundGuaranteeModel(String desc) {
        this.desc = desc;
    }

    private String desc;

}
