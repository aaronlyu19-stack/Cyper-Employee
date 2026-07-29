package cn.caijiajia.loancore.common.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 凭证同步响应
 *
 * @author wangzhicheng
 * @date 2025-11-17
 */
@Getter
@Setter
@ApiModel("凭证同步响应")
@Accessors(chain = true)
public class CertificateSyncResp extends BaseResp {


}
