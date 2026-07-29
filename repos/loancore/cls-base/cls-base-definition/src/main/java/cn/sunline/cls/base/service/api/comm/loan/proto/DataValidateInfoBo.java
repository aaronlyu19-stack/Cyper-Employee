package cn.sunline.cls.base.service.api.comm.loan.proto;


import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@ApiModel(value="验证数据解析bo")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DataValidateInfoBo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String TransType;

    private List<String> channelExceedUids;

    private List<Long> freeCoupIds;


}
