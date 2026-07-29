package cn.caijiajia.lendengine.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendNeedFaceDetectReq {

    private String uid;

    private String cardNo;

    private String openBank;

    private String userName;

    private String userMobile;

    private String idNumber;

    private String bank;

    private String assetId;

    private Map<String, Object> extParam;

}
