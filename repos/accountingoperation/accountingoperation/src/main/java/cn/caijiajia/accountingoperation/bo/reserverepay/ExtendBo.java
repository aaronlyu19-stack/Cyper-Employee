package cn.caijiajia.accountingoperation.bo.reserverepay;

import lombok.Data;

import java.util.List;

/**
 * @description: 扩展参数对象
 * @author: xiajiyun
 * @createDate: 2021-11-02 11:36 上午
 */
@Data
public class ExtendBo {

    /**
     * 调账维度：
     * TRANSVERSE:横向|LONGITUDINAL:纵向
     */
    private String adjustDimension;

    /**
     * 上传文件路径
     */
    private List<String> annexPath;

}
