package lab.s2jh.orbita.core.service.mongo;

import static org.springframework.data.mongodb.core.query.Criteria.where;

import java.io.Serializable;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.domain.Sort.Order;
import org.springframework.data.geo.Polygon;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.transaction.annotation.Transactional;

import lab.s2jh.core.pagination.GroupPropertyFilter;
import lab.s2jh.core.pagination.PropertyFilter;
import lab.s2jh.core.util.EmptyUtil;
import lab.s2jh.core.util.PageModel;
import lab.s2jh.orbita.core.entity.mongo.MongoBaseEntity;

@Transactional
public abstract class MongoBaseService<T extends MongoBaseEntity, ID extends Serializable> {
	// 获取泛型实体类
	protected Class<T> entityClass;

	@Autowired
	private MongoTemplate mongoTemplate;

	@SuppressWarnings("unchecked")
	protected Class<T> getEntityClass() {
		if (entityClass == null) {
			try {
				// 通过反射取得Entity的Class.
				Object genericClz = getClass().getGenericSuperclass();
				if (genericClz instanceof ParameterizedType) {
					entityClass = (Class<T>) ((ParameterizedType) getClass().getGenericSuperclass())
					    .getActualTypeArguments()[0];
				}
			} catch (Exception e) {}
		}
		return entityClass;
	}

	/**
	 * 根据参数分页查询结果集合<br>
	 * [分页]
	 * 
	 * @param pageNo
	 *            当前页码
	 * @param pageSize
	 *            页容量
	 * @param params
	 *            参数数组
	 * @param values
	 *            参数值数组
	 * @return 分页模型对象（不会为null）
	 */
	public PageModel<T> pageByProps(
	    int pageNo,
	    int pageSize,
	    String[] params,
	    Object[] values,
	    String order) {

		// 创建分页模型对象
		PageModel<T> page = new PageModel<T>(pageNo, pageSize);

		// 查询总记录数
		int count = countByCondition(params, values);
		page.setTotalElements(count);

		// 查询数据列表
		Query query = createQuery(params, values, order);

		// 设置分页信息
		query.skip(page.getFirstResult());
		query.limit(page.getPageSize());

		// 封装结果数据
		page.setContent(mongoTemplate.find(query, getEntityClass()));
		return page;
	}

	public int countByCondition(String[] params, Object[] values) {
		Query query = createQuery(params, values, null);
		Long count = mongoTemplate.count(query, getEntityClass());
		return count.intValue();
	}

	/**
	 * 创建带有where条件（只支持等值）和排序的Query对象
	 * 
	 * @param params
	 *            参数数组
	 * @param values
	 *            参数值数组
	 * @param order
	 *            排序
	 * @return Query对象
	 */
	protected Query createQuery(String[] params, Object[] values, String order) {
		Query query = new Query();

		// where 条件
		if (EmptyUtil.isNotEmpty(params) && EmptyUtil.isNotEmpty(values)) {
			for (int i = 0; i < params.length; i++) {
				query.addCriteria(where(params[i]).is(values[i]));
			}
		}

		// 排序
		List<Order> orderList = parseOrder(order);
		if (EmptyUtil.isNotEmpty(orderList)) {
			query.with(new Sort(orderList));
		}

		return query;
	}

	/**
	 * 解析Order字符串为所需参数
	 * 
	 * @param order
	 *            排序参数，如[id]、[id asc]、[id asc,name desc]
	 * @return Order对象集合
	 */
	protected List<Order> parseOrder(String order) {
		List<Order> list = null;
		if (EmptyUtil.isNotEmpty(order)) {
			list = new ArrayList<Order>();
			// 共有几组排序字段
			String[] fields = order.split(",");
			Order o = null;
			String[] item = null;
			for (int i = 0; i < fields.length; i++) {
				if (EmptyUtil.isEmpty(fields[i])) {
					continue;
				}
				item = fields[i].split(" ");
				if (item.length == 1) {
					o = new Order(Direction.ASC, item[0]);
				} else if (item.length == 2) {
					o = new Order(
					    "desc".equalsIgnoreCase(item[1]) ? Direction.DESC : Direction.ASC,
					    item[0]);
				} else {
					throw new RuntimeException("排序字段参数解析出错");
				}
				list.add(o);
			}
		}
		return list;
	}

	public T findOne(String id) {
		return mongoTemplate.findById(id, getEntityClass());
	}

	public List<T> findAll() {
		return mongoTemplate.findAll(getEntityClass());
	}

	public void save(T entity) {
		entity.setUpdateTime(new Date());
		mongoTemplate.save(entity);
	}

	public void remove(T entity) {
		mongoTemplate.remove(entity);

	}

	public void removeAll(String... ids) {
		if (EmptyUtil.isNotEmpty(ids)) {
			for (String id : ids) {
				mongoTemplate.remove(mongoTemplate.findById(id, getEntityClass()));
			}
		}
	}

	public void delete(Serializable... ids) {
		if (EmptyUtil.isNotEmpty(ids)) {
			for (Serializable id : ids) {
				mongoTemplate.remove(mongoTemplate.findById(id, getEntityClass()));
			}
		}
	}

	/*	public PageModel<T> findPage(
			int pageNo,
			int pageSize,
			List<GroupPropertyFilter> groups) {
			Query query = new Query();
			Criteria criteria1 = new Criteria();
			Criteria[] criterialist = new Criteria[groups.size()];
			int index_ = 0;
			for (GroupPropertyFilter group : groups) {
				List<PropertyFilter> filters = group.convertToPropertyFilters();
				Criteria criteria = new Criteria();
				Criteria[][] list = new Criteria[filters.size()][];
				if (CollectionUtils.isNotEmpty(filters)) {
					// Query and Projection Operators:
					// https://docs.mongodb.org/manual/reference/operator/query/
					for (int j = 0; j < filters.size(); j++) {// PropertyFilter filter : filters
						Object matchValue = filters.get(j).getMatchValue();
						if (matchValue == null) {
							continue;
						}
						String[] propertyNames = filters.get(j).getConvertedPropertyNames();
						list[j] = new Criteria[propertyNames.length];
						for (int i = 0; i < propertyNames.length; i++) {
							// String propertyName : propertyNames
							Pattern pattern = Pattern.compile(matchValue.toString(), Pattern.CASE_INSENSITIVE);
							switch (filters.get(j).getMatchType()) {
								case EQ:
									list[j][i] = Criteria.where(propertyNames[i]).is(matchValue);
									break;
								case NE:
									list[j][i] = Criteria.where(propertyNames[i]).ne(matchValue);
									break;
								case BK:
									list[j][i] = Criteria.where(propertyNames[i]).is(null).orOperator(Criteria.where(propertyNames[i]).is(""));
									break;
								case NB:
									list[j][i] = Criteria.where(propertyNames[i]).ne("").ne(null);
									break;
								case NU:
									list[j][i] = Criteria.where(propertyNames[i]).not();
									break;
								case NN:
									// queryItem.put(propertyName, 1);
									list[j][i] = Criteria.where(propertyNames[i]).ne(null);
									break;
								case CN:
									list[j][i] = Criteria.where(propertyNames[i]).regex(pattern);
									break;
	
								
								 * case NC: //list[j][i]=Criteria.where(propertyNames[i]).; break; case BW:
								 * list[j][i]=Criteria.where(propertyNames[i]).; break; case BN: queryItem.put(propertyName, new
								 * BasicDBObject("$not", new BasicDBObject("$regex", "^" + matchValue).append("$options", "i")));
								 * break; case EW: queryItem.put(propertyName, new BasicDBObject("$regex", matchValue +
								 * "$").append("$options", "i")); break; case EN: queryItem.put(propertyName, new
								 * BasicDBObject("$not", new BasicDBObject("$regex", matchValue + "$").append("$options", "i")));
								 * break; case BT: Assert.isTrue(matchValue.getClass().isArray(), "Match value must be array");
								 * Object[] matchValues = (Object[]) matchValue; Assert.isTrue(matchValues.length == 2,
								 * "Match value must have two value"); List<BasicDBObject> andList = Lists.newArrayList();
								 * andList.add(new BasicDBObject(propertyName, new BasicDBObject("$gte", matchValue)));
								 * andList.add(new BasicDBObject(propertyName, new BasicDBObject("$gle", matchValue)));
								 * queryItem.put("$and", andList); break;
								 
								case GT:
									list[j][i] = Criteria.where(propertyNames[i]).gt(pattern);
									break;
								case GE:
									if (matchValue instanceof Date) {
										DateTime dateTime = new DateTime(((Date) matchValue).getTime());
										list[j][i] = Criteria.where(propertyNames[i]).gte(dateTime.toDate());
									} {
									list[j][i] = Criteria.where(propertyNames[i]).gte(pattern);
								}
	
									break;
								case LT:
									list[j][i] = Criteria.where(propertyNames[i]).lt(pattern);
									break;
								case LE:
									if (matchValue instanceof Date) {
										DateTime dateTime = new DateTime(((Date) matchValue).getTime());
										list[j][i] = Criteria.where(propertyNames[i]).lte(dateTime.plusDays(1).toDate());
	
									} else if (matchValue instanceof Double) {
										list[j][i] = Criteria.where(propertyNames[i]).lte((Double) matchValue);
									} {
									list[j][i] = Criteria.where(propertyNames[i]).lte(pattern);
								}
	
									break;
								case IN:
									list[j][i] = Criteria.where(propertyNames[i]).in(pattern);
									break;
								case WINTHIN:
									if (matchValue instanceof Polygon) {
										list[j][i] = Criteria.where(propertyNames[i]).within((Polygon) matchValue);
									}
	
									break;
								default:
									throw new UnsupportedOperationException(
										"Undefined PropertyFilter MatchType: "
											+
											filters.get(j).getMatchType());
							}
						}
					}
					Criteria[] c;
					int len = 0;
					for (Criteria[] element : list) {
						len += element.length;
					}
					c = new Criteria[len];
					int index = 0;
					for (Criteria[] array : list) {
						for (Criteria element : array) {
							c[index++] = element;
						}
					}
					if (group.getGroupType().equals(GroupPropertyFilter.GROUP_OPERATION_OR)) {
						criteria.orOperator(c);
					} else {
						criteria.andOperator(c);
	
					}
				}
	
				criterialist[index_] = criteria;
				index_++;
			}
			criteria1.andOperator(criterialist);
			query.addCriteria(criteria1);
			System.err.println("criteria:" + query);
			// 创建分页模型对象
			PageModel<T> page = new PageModel<T>(pageNo, pageSize);
	
			// 查询总记录数
			Long count = mongoTemplate.count(query, getEntityClass());
			page.setTotalElements(count.intValue());
			// 设置分页信息
			query.skip(page.getFirstResult());
			query.limit(page.getPageSize());
			// 封装结果数据
			page.setContent(mongoTemplate.find(query, getEntityClass()));
			return page;
		}*/
	public PageModel<T> findPage(int pageNo, int pageSize, GroupPropertyFilter groupPropertyFilter) {
		return findPage(pageNo, pageSize, groupPropertyFilter, null);
	}

	public PageModel<T> findPage(
	    int pageNo,
	    int pageSize,
	    GroupPropertyFilter groupPropertyFilter,
	    Sort sort) {

		Query query = new Query();
		List<PropertyFilter> filters = groupPropertyFilter.convertToPropertyFilters();
		Criteria criteria = new Criteria();
		Criteria[][] list = new Criteria[filters.size()][];
		if (CollectionUtils.isNotEmpty(filters)) {
			for (int j = 0; j < filters.size(); j++) {
				Object matchValue = filters.get(j).getMatchValue();
				if (matchValue == null) {
					continue;
				}
				String[] propertyNames = filters.get(j).getConvertedPropertyNames();
				list[j] = new Criteria[propertyNames.length];
				for (int i = 0; i < propertyNames.length; i++) {
					Pattern pattern = null;
					if (!(matchValue instanceof Polygon) && !(matchValue instanceof Boolean)) {
						pattern = Pattern.compile(matchValue.toString(), Pattern.CASE_INSENSITIVE);
					}

					switch (filters.get(j).getMatchType()) {
						case EQ:
							list[j][i] = Criteria.where(propertyNames[i]).is(matchValue);
							break;
						case NE:
							list[j][i] = Criteria.where(propertyNames[i]).ne(matchValue);
							break;
						case BK:
							list[j][i] = Criteria
							    .where(propertyNames[i])
							    .is(null)
							    .orOperator(
							        Criteria
							            .where(
							                propertyNames[i])
							            .is(""));
							break;
						case NB:
							list[j][i] = Criteria.where(propertyNames[i]).ne("").ne(null);
							break;
						case NU:
							list[j][i] = Criteria.where(propertyNames[i]).not();
							break;
						case NN:
							list[j][i] = Criteria.where(propertyNames[i]).ne(null);
							break;
						case CN:
							list[j][i] = Criteria.where(propertyNames[i]).regex(pattern);
							break;
						case EXS:
							list[j][i] = Criteria.where(propertyNames[i]).exists((Boolean) matchValue);
							break;
						case GT:
							list[j][i] = Criteria.where(propertyNames[i]).gt(pattern);
							break;
						case GE:
							if (matchValue instanceof Date) {
								list[j][i] = Criteria.where(propertyNames[i]).gte(matchValue);
							} else {
								list[j][i] = Criteria.where(propertyNames[i]).gte(pattern);
							}
							break;
						case LT:
							list[j][i] = Criteria.where(propertyNames[i]).lt(pattern);
							break;
						case LE:
							if (matchValue instanceof Date) {
								list[j][i] = Criteria.where(propertyNames[i]).lte(matchValue);
							} else if (matchValue instanceof Number) {
								list[j][i] = Criteria.where(propertyNames[i]).lte(matchValue);
							} else {
								list[j][i] = Criteria.where(propertyNames[i]).lte(pattern);
							}

							break;
						case IN:
							list[j][i] = Criteria.where(propertyNames[i]).in(pattern);
							break;
						case WINTHIN:
							if (matchValue instanceof Polygon) {
								list[j][i] = Criteria.where(propertyNames[i]).within((Polygon) matchValue);
							}

							break;
						case NEAR:
							list[j][i] = Criteria.where(propertyNames[i]).nearSphere((GeoJsonPoint) matchValue);
							break;
						default:
							throw new UnsupportedOperationException(
							    "Undefined PropertyFilter MatchType: "
							        +
							        filters.get(j).getMatchType());
					}
				}
			}
			Criteria[] c;
			int len = 0;
			for (Criteria[] element : list) {
				if (element != null) {
					len += element.length;
				}
			}
			c = new Criteria[len];
			int index = 0;
			for (Criteria[] array : list) {
				if (array != null) {
					for (Criteria element : array) {
						c[index++] = element;
					}
				}
			}
			if (groupPropertyFilter.getGroupType().equals(GroupPropertyFilter.GROUP_OPERATION_OR)) {
				criteria.orOperator(c);
			} else {
				criteria.andOperator(c);
			}
		}
		query.addCriteria(criteria);
		System.err.println("query:" + query);

		// 创建分页模型对象
		PageModel<T> page = new PageModel<T>(pageNo, pageSize);

		// 查询总记录数
		Long count = mongoTemplate.count(query, getEntityClass());
		page.setTotalElements(count.intValue());
		if (sort != null) {
			query.with(sort);
		}

		// 设置分页信息
		query.skip(page.getFirstResult());
		query.limit(page.getPageSize());
		// 封装结果数据
		page.setContent(mongoTemplate.find(query, getEntityClass()));
		return page;
	}

	public List<T> findByIds(List<String> ids) {
		Query query = new Query();
		query.addCriteria(Criteria.where("_id").in(ids));
		return mongoTemplate.find(query, getEntityClass());
	}

	public List<T> findEnabledByIds(List<String> ids) {
		Query query = new Query();
		query.addCriteria(Criteria.where("_id").in(ids));
		query.addCriteria(Criteria.where("disabled").is(false));
		return mongoTemplate.find(query, getEntityClass());
	}

	public List<T> findBy(String field, Object value) {
		Query query = new Query();
		query.addCriteria(Criteria.where(field).is(value));
		return mongoTemplate.find(query, getEntityClass());
	}

	public List<T> findEnabledBy(String field, Object value) {
		Query query = new Query();
		query.addCriteria(Criteria.where(field).is(value));
		query.addCriteria(Criteria.where("disabled").is(false));
		return mongoTemplate.find(query, getEntityClass());
	}

}
