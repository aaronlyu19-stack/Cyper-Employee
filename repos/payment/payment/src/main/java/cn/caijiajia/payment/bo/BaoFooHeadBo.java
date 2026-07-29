package cn.caijiajia.payment.bo;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by huchaofeng on 2017/8/3.
 */
@JsonAutoDetect
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class BaoFooHeadBo {

    @JsonProperty("version")
    private String version;

    @JsonProperty("txn_sub_type")
    private String txnSubType;

    @JsonProperty("biz_type")
    private String bizType;

    @JsonProperty("terminal_id")
    private String terminalId;

    @JsonProperty("member_id")
    private String memberId;

    @JsonProperty("data_type")
    private String dataType;

    @JsonProperty("data_content")
    private String dataContent;


}
