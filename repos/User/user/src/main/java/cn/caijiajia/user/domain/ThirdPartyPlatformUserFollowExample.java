package cn.caijiajia.user.domain;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ThirdPartyPlatformUserFollowExample {
	protected String orderByClause;

	protected boolean distinct;

	protected List<Criteria> oredCriteria;

	public ThirdPartyPlatformUserFollowExample() {
		oredCriteria = new ArrayList<Criteria>();
	}

	public void setOrderByClause(String orderByClause) {
		this.orderByClause = orderByClause;
	}

	public String getOrderByClause() {
		return orderByClause;
	}

	public void setDistinct(boolean distinct) {
		this.distinct = distinct;
	}

	public boolean isDistinct() {
		return distinct;
	}

	public List<Criteria> getOredCriteria() {
		return oredCriteria;
	}

	public void or(Criteria criteria) {
		oredCriteria.add(criteria);
	}

	public Criteria or() {
		Criteria criteria = createCriteriaInternal();
		oredCriteria.add(criteria);
		return criteria;
	}

	public Criteria createCriteria() {
		Criteria criteria = createCriteriaInternal();
		if (oredCriteria.size() == 0) {
			oredCriteria.add(criteria);
		}
		return criteria;
	}

	protected Criteria createCriteriaInternal() {
		Criteria criteria = new Criteria();
		return criteria;
	}

	public void clear() {
		oredCriteria.clear();
		orderByClause = null;
		distinct = false;
	}

	protected abstract static class GeneratedCriteria {
		protected List<Criterion> criteria;

		protected GeneratedCriteria() {
			super();
			criteria = new ArrayList<Criterion>();
		}

		public boolean isValid() {
			return criteria.size() > 0;
		}

		public List<Criterion> getAllCriteria() {
			return criteria;
		}

		public List<Criterion> getCriteria() {
			return criteria;
		}

		protected void addCriterion(String condition) {
			if (condition == null) {
				throw new RuntimeException("Value for condition cannot be null");
			}
			criteria.add(new Criterion(condition));
		}

		protected void addCriterion(String condition, Object value, String property) {
			if (value == null) {
				throw new RuntimeException("Value for " + property + " cannot be null");
			}
			criteria.add(new Criterion(condition, value));
		}

		protected void addCriterion(String condition, Object value1, Object value2, String property) {
			if (value1 == null || value2 == null) {
				throw new RuntimeException("Between values for " + property + " cannot be null");
			}
			criteria.add(new Criterion(condition, value1, value2));
		}

		public Criteria andIdIsNull() {
			addCriterion("`id` is null");
			return (Criteria) this;
		}

		public Criteria andIdIsNotNull() {
			addCriterion("`id` is not null");
			return (Criteria) this;
		}

		public Criteria andIdEqualTo(Long value) {
			addCriterion("`id` =", value, "id");
			return (Criteria) this;
		}

		public Criteria andIdNotEqualTo(Long value) {
			addCriterion("`id` <>", value, "id");
			return (Criteria) this;
		}

		public Criteria andIdGreaterThan(Long value) {
			addCriterion("`id` >", value, "id");
			return (Criteria) this;
		}

		public Criteria andIdGreaterThanOrEqualTo(Long value) {
			addCriterion("`id` >=", value, "id");
			return (Criteria) this;
		}

		public Criteria andIdLessThan(Long value) {
			addCriterion("`id` <", value, "id");
			return (Criteria) this;
		}

		public Criteria andIdLessThanOrEqualTo(Long value) {
			addCriterion("`id` <=", value, "id");
			return (Criteria) this;
		}

		public Criteria andIdIn(List<Long> values) {
			addCriterion("`id` in", values, "id");
			return (Criteria) this;
		}

		public Criteria andIdNotIn(List<Long> values) {
			addCriterion("`id` not in", values, "id");
			return (Criteria) this;
		}

		public Criteria andIdBetween(Long value1, Long value2) {
			addCriterion("`id` between", value1, value2, "id");
			return (Criteria) this;
		}

		public Criteria andIdNotBetween(Long value1, Long value2) {
			addCriterion("`id` not between", value1, value2, "id");
			return (Criteria) this;
		}

		public Criteria andOpenIdIsNull() {
			addCriterion("`open_id` is null");
			return (Criteria) this;
		}

		public Criteria andOpenIdIsNotNull() {
			addCriterion("`open_id` is not null");
			return (Criteria) this;
		}

		public Criteria andOpenIdEqualTo(String value) {
			addCriterion("`open_id` =", value, "openId");
			return (Criteria) this;
		}

		public Criteria andOpenIdNotEqualTo(String value) {
			addCriterion("`open_id` <>", value, "openId");
			return (Criteria) this;
		}

		public Criteria andOpenIdGreaterThan(String value) {
			addCriterion("`open_id` >", value, "openId");
			return (Criteria) this;
		}

		public Criteria andOpenIdGreaterThanOrEqualTo(String value) {
			addCriterion("`open_id` >=", value, "openId");
			return (Criteria) this;
		}

		public Criteria andOpenIdLessThan(String value) {
			addCriterion("`open_id` <", value, "openId");
			return (Criteria) this;
		}

		public Criteria andOpenIdLessThanOrEqualTo(String value) {
			addCriterion("`open_id` <=", value, "openId");
			return (Criteria) this;
		}

		public Criteria andOpenIdLike(String value) {
			addCriterion("`open_id` like", value, "openId");
			return (Criteria) this;
		}

		public Criteria andOpenIdNotLike(String value) {
			addCriterion("`open_id` not like", value, "openId");
			return (Criteria) this;
		}

		public Criteria andOpenIdIn(List<String> values) {
			addCriterion("`open_id` in", values, "openId");
			return (Criteria) this;
		}

		public Criteria andOpenIdNotIn(List<String> values) {
			addCriterion("`open_id` not in", values, "openId");
			return (Criteria) this;
		}

		public Criteria andOpenIdBetween(String value1, String value2) {
			addCriterion("`open_id` between", value1, value2, "openId");
			return (Criteria) this;
		}

		public Criteria andOpenIdNotBetween(String value1, String value2) {
			addCriterion("`open_id` not between", value1, value2, "openId");
			return (Criteria) this;
		}

		public Criteria andFollowStatusIsNull() {
			addCriterion("`follow_status` is null");
			return (Criteria) this;
		}

		public Criteria andFollowStatusIsNotNull() {
			addCriterion("`follow_status` is not null");
			return (Criteria) this;
		}

		public Criteria andFollowStatusEqualTo(String value) {
			addCriterion("`follow_status` =", value, "followStatus");
			return (Criteria) this;
		}

		public Criteria andFollowStatusNotEqualTo(String value) {
			addCriterion("`follow_status` <>", value, "followStatus");
			return (Criteria) this;
		}

		public Criteria andFollowStatusGreaterThan(String value) {
			addCriterion("`follow_status` >", value, "followStatus");
			return (Criteria) this;
		}

		public Criteria andFollowStatusGreaterThanOrEqualTo(String value) {
			addCriterion("`follow_status` >=", value, "followStatus");
			return (Criteria) this;
		}

		public Criteria andFollowStatusLessThan(String value) {
			addCriterion("`follow_status` <", value, "followStatus");
			return (Criteria) this;
		}

		public Criteria andFollowStatusLessThanOrEqualTo(String value) {
			addCriterion("`follow_status` <=", value, "followStatus");
			return (Criteria) this;
		}

		public Criteria andFollowStatusLike(String value) {
			addCriterion("`follow_status` like", value, "followStatus");
			return (Criteria) this;
		}

		public Criteria andFollowStatusNotLike(String value) {
			addCriterion("`follow_status` not like", value, "followStatus");
			return (Criteria) this;
		}

		public Criteria andFollowStatusIn(List<String> values) {
			addCriterion("`follow_status` in", values, "followStatus");
			return (Criteria) this;
		}

		public Criteria andFollowStatusNotIn(List<String> values) {
			addCriterion("`follow_status` not in", values, "followStatus");
			return (Criteria) this;
		}

		public Criteria andFollowStatusBetween(String value1, String value2) {
			addCriterion("`follow_status` between", value1, value2, "followStatus");
			return (Criteria) this;
		}

		public Criteria andFollowStatusNotBetween(String value1, String value2) {
			addCriterion("`follow_status` not between", value1, value2, "followStatus");
			return (Criteria) this;
		}

		public Criteria andFirstFollowAtIsNull() {
			addCriterion("`first_follow_at` is null");
			return (Criteria) this;
		}

		public Criteria andFirstFollowAtIsNotNull() {
			addCriterion("`first_follow_at` is not null");
			return (Criteria) this;
		}

		public Criteria andFirstFollowAtEqualTo(Date value) {
			addCriterion("`first_follow_at` =", value, "firstFollowAt");
			return (Criteria) this;
		}

		public Criteria andFirstFollowAtNotEqualTo(Date value) {
			addCriterion("`first_follow_at` <>", value, "firstFollowAt");
			return (Criteria) this;
		}

		public Criteria andFirstFollowAtGreaterThan(Date value) {
			addCriterion("`first_follow_at` >", value, "firstFollowAt");
			return (Criteria) this;
		}

		public Criteria andFirstFollowAtGreaterThanOrEqualTo(Date value) {
			addCriterion("`first_follow_at` >=", value, "firstFollowAt");
			return (Criteria) this;
		}

		public Criteria andFirstFollowAtLessThan(Date value) {
			addCriterion("`first_follow_at` <", value, "firstFollowAt");
			return (Criteria) this;
		}

		public Criteria andFirstFollowAtLessThanOrEqualTo(Date value) {
			addCriterion("`first_follow_at` <=", value, "firstFollowAt");
			return (Criteria) this;
		}

		public Criteria andFirstFollowAtIn(List<Date> values) {
			addCriterion("`first_follow_at` in", values, "firstFollowAt");
			return (Criteria) this;
		}

		public Criteria andFirstFollowAtNotIn(List<Date> values) {
			addCriterion("`first_follow_at` not in", values, "firstFollowAt");
			return (Criteria) this;
		}

		public Criteria andFirstFollowAtBetween(Date value1, Date value2) {
			addCriterion("`first_follow_at` between", value1, value2, "firstFollowAt");
			return (Criteria) this;
		}

		public Criteria andFirstFollowAtNotBetween(Date value1, Date value2) {
			addCriterion("`first_follow_at` not between", value1, value2, "firstFollowAt");
			return (Criteria) this;
		}

		public Criteria andLastUnfollowAtIsNull() {
			addCriterion("`last_unfollow_at` is null");
			return (Criteria) this;
		}

		public Criteria andLastUnfollowAtIsNotNull() {
			addCriterion("`last_unfollow_at` is not null");
			return (Criteria) this;
		}

		public Criteria andLastUnfollowAtEqualTo(Date value) {
			addCriterion("`last_unfollow_at` =", value, "lastUnfollowAt");
			return (Criteria) this;
		}

		public Criteria andLastUnfollowAtNotEqualTo(Date value) {
			addCriterion("`last_unfollow_at` <>", value, "lastUnfollowAt");
			return (Criteria) this;
		}

		public Criteria andLastUnfollowAtGreaterThan(Date value) {
			addCriterion("`last_unfollow_at` >", value, "lastUnfollowAt");
			return (Criteria) this;
		}

		public Criteria andLastUnfollowAtGreaterThanOrEqualTo(Date value) {
			addCriterion("`last_unfollow_at` >=", value, "lastUnfollowAt");
			return (Criteria) this;
		}

		public Criteria andLastUnfollowAtLessThan(Date value) {
			addCriterion("`last_unfollow_at` <", value, "lastUnfollowAt");
			return (Criteria) this;
		}

		public Criteria andLastUnfollowAtLessThanOrEqualTo(Date value) {
			addCriterion("`last_unfollow_at` <=", value, "lastUnfollowAt");
			return (Criteria) this;
		}

		public Criteria andLastUnfollowAtIn(List<Date> values) {
			addCriterion("`last_unfollow_at` in", values, "lastUnfollowAt");
			return (Criteria) this;
		}

		public Criteria andLastUnfollowAtNotIn(List<Date> values) {
			addCriterion("`last_unfollow_at` not in", values, "lastUnfollowAt");
			return (Criteria) this;
		}

		public Criteria andLastUnfollowAtBetween(Date value1, Date value2) {
			addCriterion("`last_unfollow_at` between", value1, value2, "lastUnfollowAt");
			return (Criteria) this;
		}

		public Criteria andLastUnfollowAtNotBetween(Date value1, Date value2) {
			addCriterion("`last_unfollow_at` not between", value1, value2, "lastUnfollowAt");
			return (Criteria) this;
		}

		public Criteria andCreatedAtIsNull() {
			addCriterion("`created_at` is null");
			return (Criteria) this;
		}

		public Criteria andCreatedAtIsNotNull() {
			addCriterion("`created_at` is not null");
			return (Criteria) this;
		}

		public Criteria andCreatedAtEqualTo(Date value) {
			addCriterion("`created_at` =", value, "createdAt");
			return (Criteria) this;
		}

		public Criteria andCreatedAtNotEqualTo(Date value) {
			addCriterion("`created_at` <>", value, "createdAt");
			return (Criteria) this;
		}

		public Criteria andCreatedAtGreaterThan(Date value) {
			addCriterion("`created_at` >", value, "createdAt");
			return (Criteria) this;
		}

		public Criteria andCreatedAtGreaterThanOrEqualTo(Date value) {
			addCriterion("`created_at` >=", value, "createdAt");
			return (Criteria) this;
		}

		public Criteria andCreatedAtLessThan(Date value) {
			addCriterion("`created_at` <", value, "createdAt");
			return (Criteria) this;
		}

		public Criteria andCreatedAtLessThanOrEqualTo(Date value) {
			addCriterion("`created_at` <=", value, "createdAt");
			return (Criteria) this;
		}

		public Criteria andCreatedAtIn(List<Date> values) {
			addCriterion("`created_at` in", values, "createdAt");
			return (Criteria) this;
		}

		public Criteria andCreatedAtNotIn(List<Date> values) {
			addCriterion("`created_at` not in", values, "createdAt");
			return (Criteria) this;
		}

		public Criteria andCreatedAtBetween(Date value1, Date value2) {
			addCriterion("`created_at` between", value1, value2, "createdAt");
			return (Criteria) this;
		}

		public Criteria andCreatedAtNotBetween(Date value1, Date value2) {
			addCriterion("`created_at` not between", value1, value2, "createdAt");
			return (Criteria) this;
		}

		public Criteria andUpdatedAtIsNull() {
			addCriterion("`updated_at` is null");
			return (Criteria) this;
		}

		public Criteria andUpdatedAtIsNotNull() {
			addCriterion("`updated_at` is not null");
			return (Criteria) this;
		}

		public Criteria andUpdatedAtEqualTo(Date value) {
			addCriterion("`updated_at` =", value, "updatedAt");
			return (Criteria) this;
		}

		public Criteria andUpdatedAtNotEqualTo(Date value) {
			addCriterion("`updated_at` <>", value, "updatedAt");
			return (Criteria) this;
		}

		public Criteria andUpdatedAtGreaterThan(Date value) {
			addCriterion("`updated_at` >", value, "updatedAt");
			return (Criteria) this;
		}

		public Criteria andUpdatedAtGreaterThanOrEqualTo(Date value) {
			addCriterion("`updated_at` >=", value, "updatedAt");
			return (Criteria) this;
		}

		public Criteria andUpdatedAtLessThan(Date value) {
			addCriterion("`updated_at` <", value, "updatedAt");
			return (Criteria) this;
		}

		public Criteria andUpdatedAtLessThanOrEqualTo(Date value) {
			addCriterion("`updated_at` <=", value, "updatedAt");
			return (Criteria) this;
		}

		public Criteria andUpdatedAtIn(List<Date> values) {
			addCriterion("`updated_at` in", values, "updatedAt");
			return (Criteria) this;
		}

		public Criteria andUpdatedAtNotIn(List<Date> values) {
			addCriterion("`updated_at` not in", values, "updatedAt");
			return (Criteria) this;
		}

		public Criteria andUpdatedAtBetween(Date value1, Date value2) {
			addCriterion("`updated_at` between", value1, value2, "updatedAt");
			return (Criteria) this;
		}

		public Criteria andUpdatedAtNotBetween(Date value1, Date value2) {
			addCriterion("`updated_at` not between", value1, value2, "updatedAt");
			return (Criteria) this;
		}
	}

	public static class Criteria extends GeneratedCriteria {

		protected Criteria() {
			super();
		}
	}

	public static class Criterion {
		private String condition;

		private Object value;

		private Object secondValue;

		private boolean noValue;

		private boolean singleValue;

		private boolean betweenValue;

		private boolean listValue;

		private String typeHandler;

		public String getCondition() {
			return condition;
		}

		public Object getValue() {
			return value;
		}

		public Object getSecondValue() {
			return secondValue;
		}

		public boolean isNoValue() {
			return noValue;
		}

		public boolean isSingleValue() {
			return singleValue;
		}

		public boolean isBetweenValue() {
			return betweenValue;
		}

		public boolean isListValue() {
			return listValue;
		}

		public String getTypeHandler() {
			return typeHandler;
		}

		protected Criterion(String condition) {
			super();
			this.condition = condition;
			this.typeHandler = null;
			this.noValue = true;
		}

		protected Criterion(String condition, Object value, String typeHandler) {
			super();
			this.condition = condition;
			this.value = value;
			this.typeHandler = typeHandler;
			if (value instanceof List<?>) {
				this.listValue = true;
			} else {
				this.singleValue = true;
			}
		}

		protected Criterion(String condition, Object value) {
			this(condition, value, null);
		}

		protected Criterion(String condition, Object value, Object secondValue, String typeHandler) {
			super();
			this.condition = condition;
			this.value = value;
			this.secondValue = secondValue;
			this.typeHandler = typeHandler;
			this.betweenValue = true;
		}

		protected Criterion(String condition, Object value, Object secondValue) {
			this(condition, value, secondValue, null);
		}
	}
}