package cn.caijiajia.payment.domain.dto;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Optional;

@Data
public class BPMDiyDTO {
    private String newValue;
    private boolean highLight;
    private String oldValue;
    private String columnName;

    public static BPMDiyDTO build(String oldValue, String newValue, String columnName) {
        BPMDiyDTO bpmDiyDTO = new BPMDiyDTO();
        bpmDiyDTO.setNewValue(newValue);
        bpmDiyDTO.setOldValue(oldValue);
        bpmDiyDTO.setColumnName(columnName);
        boolean highLight = !Optional.ofNullable(oldValue).orElse("").equals(Optional.ofNullable(newValue).orElse(""));
        bpmDiyDTO.setHighLight(highLight);
        return bpmDiyDTO;
    }

    public static BPMDiyDTO buildValueNotNull(String oldValue, String newValue, String columnName) {
        if (StringUtils.isAllBlank(oldValue, newValue)) {
            return null;
        }
        BPMDiyDTO bpmDiyDTO = new BPMDiyDTO();
        bpmDiyDTO.setNewValue(newValue);
        bpmDiyDTO.setOldValue(oldValue);
        bpmDiyDTO.setColumnName(columnName);
        boolean highLight = !Optional.ofNullable(oldValue).orElse("").equals(Optional.ofNullable(newValue).orElse(""));
        bpmDiyDTO.setHighLight(highLight);
        return bpmDiyDTO;
    }

}
