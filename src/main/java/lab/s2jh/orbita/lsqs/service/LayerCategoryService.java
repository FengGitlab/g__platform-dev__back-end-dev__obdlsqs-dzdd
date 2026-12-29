package lab.s2jh.orbita.lsqs.service;

import lab.s2jh.core.util.EmptyUtil;
import lab.s2jh.core.util.OptionTree;
import lab.s2jh.orbita.core.service.mongo.MongoBaseService;
import lab.s2jh.orbita.lsqs.entity.LayerCategory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional
public class LayerCategoryService extends MongoBaseService<LayerCategory, String> {

    @Autowired
    private MongoTemplate mongoTemplate;

    public List<Map<String, Object>> option(List<LayerCategory> layerCategories) {
        if (EmptyUtil.isEmpty(layerCategories)) {
            return null;
        }

        OptionTree tree = new OptionTree("root", null);
        layerCategories.forEach(layerCategory -> {
            String thematicType = layerCategory.getThematicType();
            String project = layerCategory.getProject();
            OptionTree thematicTypeTree = tree.child(thematicType, thematicType);
            thematicTypeTree.child(project, layerCategory.getId());
        });

        return OptionTree.getChildrenJson(tree);
    }

    public List<Map<String, Object>> getEnabledAllCategoryOption() {
        Query query = new Query();
        query.addCriteria(Criteria.where("disabled").is(Boolean.FALSE));
        query.with(new Sort(new Sort.Order(Sort.Direction.ASC, "sort")));
        List<LayerCategory> layerCategories = mongoTemplate.find(query, getEntityClass());
        return option(layerCategories);
    }

    public List<Map<String, Object>> getAllCategoryOptionByIds(List<String> categoryIds) {
        Query query = new Query();
        query.addCriteria(Criteria.where("disabled").is(Boolean.FALSE));
        query.addCriteria(Criteria.where("id").in(categoryIds));
        query.with(new Sort(new Sort.Order(Sort.Direction.ASC, "sort")));
        List<LayerCategory> layerCategories = mongoTemplate.find(query, getEntityClass());
        return option(layerCategories);
    }

}
