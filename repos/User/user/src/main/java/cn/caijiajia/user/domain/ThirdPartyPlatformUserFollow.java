package cn.caijiajia.user.domain;

import java.util.Date;

/**
 * ThirdPartyPlatformUserFollow
 */
public class ThirdPartyPlatformUserFollow {
	private Long id;

	private String openId;

	private String followStatus;

	private Date firstFollowAt;

	private Date lastUnfollowAt;

	private Date createdAt;

	private Date updatedAt;

	/**
	 * ThirdPartyPlatformUserFollow
	 * @param id id
	 * @param openId openId
	 * @param followStatus followStatus
	 * @param firstFollowAt firstFollowAt
	 * @param lastUnfollowAt lastUnfollowAt
	 * @param createdAt createdAt
	 * @param updatedAt updatedAt
	 */
	public ThirdPartyPlatformUserFollow(Long id, String openId, String followStatus, Date firstFollowAt, Date lastUnfollowAt, Date createdAt, Date updatedAt) {
		this.id = id;
		this.openId = openId;
		this.followStatus = followStatus;
		this.firstFollowAt = firstFollowAt;
		this.lastUnfollowAt = lastUnfollowAt;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
	}

	/**
	 * ThirdPartyPlatformUserFollow
	 */
	public ThirdPartyPlatformUserFollow() {
		super();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getOpenId() {
		return openId;
	}

	public void setOpenId(String openId) {
		this.openId = openId == null ? null : openId.trim();
	}

	public String getFollowStatus() {
		return followStatus;
	}

	public void setFollowStatus(String followStatus) {
		this.followStatus = followStatus == null ? null : followStatus.trim();
	}

	public Date getFirstFollowAt() {
		return firstFollowAt;
	}

	public void setFirstFollowAt(Date firstFollowAt) {
		this.firstFollowAt = firstFollowAt;
	}

	public Date getLastUnfollowAt() {
		return lastUnfollowAt;
	}

	public void setLastUnfollowAt(Date lastUnfollowAt) {
		this.lastUnfollowAt = lastUnfollowAt;
	}

	public Date getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Date createdAt) {
		this.createdAt = createdAt;
	}

	public Date getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(Date updatedAt) {
		this.updatedAt = updatedAt;
	}
}