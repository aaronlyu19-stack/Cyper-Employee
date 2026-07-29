package cn.caijiajia.lendengine.service.impl.esign.templateparamconfig;

import lombok.Data;

import java.util.Date;

/**
 * @author: handian
 * @Date: 2021/10/12 6:04 下午
 * @Description:
 */
@Data
public class EsignTemplateParamConfig {

    private Long id;

    private String templateCode;

    private String paramKey;

    private String paramDesc;

    private String paramCalcRef;

    private String remark;

    private Date createdAt;

    private String createdBy;

    private Date updatedAt;

    private String updatedBy;

    private Integer versionNumber;
}
