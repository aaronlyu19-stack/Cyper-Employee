package cn.caijiajia.lendengine.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendNeedFaceDetectResp extends LendengineBaseResp {

    private Boolean needFaceDetect;

}
