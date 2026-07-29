package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 文件生成类型
 *
 * @Author wangjingyuan
 * @Date 2019-06-12 11:27
 * @Version 1.0
 **/
@Getter
@AllArgsConstructor
public enum FileGenTypeEnum {
    LEND("放款文件"),
    REPAY("还款文件"),
    REPAYDETAIL("还款明细文件"),
    REPAYRECON("还款对账文件"),
    LIQUIDATION("还款清算文件"),
    SETTLE("结清文件"),
    LENDRECON("放款对账文件"),
    BATCHRESULTFILE("批扣结果文件"),
    REPAYPLAN("还款计划文件"),
    CUSTINFO("客户信息文件"),
    IMAGEFILE("影像资料"),
    FRONTIMAGE("正面影像资料"),
    BACKIMAGE("反面影像资料"),
    LIVEPHOTO("活体照片"),
    CONTRACTUPLOAD("合同上传"),
    CONTRACTRECHARGE("合同回灌"),
    CALLBACKCONTRACTRECHARGE("文件网关回调合同回灌"),
    CREDITIMAGEFILE("授信影像资料上传"),
    CREDITCONTRACTUPLOAD("授信协议上传"),
    LOANCONTRACTUPLOAD("放款协议上传"),
    WAITWITHHOLDFILE("待扣文件信息"),
    TOTALACCOUNT("总账文件"),
    CLAIM("回购文件"),
    PROMOTELIMIT("提额文件"),
    MARGINFILE("代偿文件"),
    BUYBACKFILE("回购还款订单上传资方"),
    BUYBACKFILE_SUM("回购还款订单上传资方"),
    HB_LENDREPAYPLAN("数禾放款还款计划文件"),
    HB_REPAYMODIFYPLAN("数禾还款计划变更文件"),
    MARGINORDERDETAIL("代偿后还款借据变更文件"),
    CREDITLIMIT("授信额度信息文件"),
    WITHHOLDFILE("代扣指令文件"),
    DEBTTRANSFERFILE("债转申请文件"),
    ;

    private String desc;

    /**
     * 获取字符串对应的类型
     *
     * @param value
     * @return
     */
    public static FileGenTypeEnum getEnum(String value) {
        for (FileGenTypeEnum curEnum : FileGenTypeEnum.values()) {
            if (curEnum.toString().equals(value)) {
                return curEnum;
            }
        }
        return null;
    }
}
