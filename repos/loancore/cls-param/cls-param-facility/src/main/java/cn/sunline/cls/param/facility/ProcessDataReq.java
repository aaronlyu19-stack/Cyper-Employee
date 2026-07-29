package cn.sunline.cls.param.facility;

import java.io.Serializable;
import java.util.Date;

public class ProcessDataReq implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private String issue;
	
	private String description;
	
	private String summary;
	
	private Date dueDate;

	public String getIssue() {
		return issue;
	}

	public void setIssue(String issue) {
		this.issue = issue;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getSummary() {
		return summary;
	}

	public void setSummary(String summary) {
		this.summary = summary;
	}

	public Date getDueDate() {
		return dueDate;
	}

	public void setDueDate(Date dueDate) {
		this.dueDate = dueDate;
	}

    public ProcessDataReq(String issue, String description, String summary, Date dueDate) {
        this.issue = issue;
        this.description = description;
        this.summary = summary;
        this.dueDate = dueDate;
    }

    public ProcessDataReq() {
    }

    @Override
    public String toString() {
        return "ProcessDataReq{" +
                "issue='" + issue + '\'' +
                ", description='" + description + '\'' +
                ", summary='" + summary + '\'' +
                ", dueDate=" + dueDate +
                '}';
    }
}
