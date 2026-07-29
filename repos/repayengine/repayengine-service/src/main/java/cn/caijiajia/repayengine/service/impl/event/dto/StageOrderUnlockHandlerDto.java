package cn.caijiajia.repayengine.service.impl.event.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2020/11/30
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StageOrderUnlockHandlerDto {

    private String bizSerial;
}
