package lab.s2jh.orbita.lsqs.service;

import com.mongodb.BasicDBObject;
import lab.s2jh.core.util.EmptyUtil;
import lab.s2jh.orbita.core.service.mongo.MongoBaseService;
import lab.s2jh.orbita.lsqs.entity.StoredImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class StoredImageService extends MongoBaseService<StoredImage, String> {

	@Autowired
	private MongoTemplate mongoTemplate;

	public List<StoredImage> findEnabledByProjectAndPosition(String categoryId, String position) {
		Query query = new Query();

		if (EmptyUtil.isNotEmpty(categoryId)) {
			query.addCriteria(Criteria.where("layerCategoryId").is(categoryId));
		}
		if (EmptyUtil.isNotEmpty(position)) {
			query.addCriteria(Criteria.where("position").is(position));
		}
		query.addCriteria(Criteria.where("disabled").is(false));
		query.with(new Sort(Direction.ASC, "phaseSort"));

		return mongoTemplate.find(query, getEntityClass());
	}

	@SuppressWarnings("unchecked")
	public List<String> positionOption() {
		return mongoTemplate.getCollection(mongoTemplate.getCollectionName(getEntityClass())).distinct("position");
	}

	@SuppressWarnings("unchecked")
	public List<String> getCategoryIdsByPosition(String position) {
		Map<String, Object> queryMap = new HashMap<>();
		queryMap.put("position", position);
		queryMap.put("disabled", Boolean.FALSE);

		return mongoTemplate
		    .getCollection(mongoTemplate.getCollectionName(getEntityClass()))
		    .distinct("layerCategoryId", new BasicDBObject(queryMap));
	}

}
