package cn.sunline.cls.param.surface.api.protocol.item;

import cn.sunline.cls.param.enums.ApprovalStatus;
import cn.sunline.common.enums.Indicator;

import java.util.List;

public class ProductVO {


    private  String parentID;

    private  String id;

    private  String name;

    private ApprovalStatus approvalStatus = ApprovalStatus.N;

    private  String url;

    private  Integer level;

    private Indicator status;


    public ApprovalStatus getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(ApprovalStatus approvalStatus) {
        if (approvalStatus !=null ) {
            this.approvalStatus = approvalStatus;
        }
    }

    public Indicator getStatus() {
        return status;
    }

    public void setStatus(Indicator status) {
        this.status = status;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    private List<ProductVO> nodes;

    public List<ProductVO> getNodes() {
        return nodes;
    }

    public void setNodes(List<ProductVO> nodes) {
        this.nodes = nodes;
    }

    public String getParentID() {
        return parentID;
    }

    public void setParentID(String parentID) {
        this.parentID = parentID;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
