package com.garden.shop.util;

import com.garden.shop.model.*;
import com.garden.shop.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DatabaseInitializer {

    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CartRepository cartRepository;

    @PostConstruct
    public void initDatabase() {
        // 初始化分类，仅在分类表为空时
        if (categoryRepository.count() == 0) {
            initCategories();
        }
        
        // 初始化产品，仅在产品表为空时
        if (productRepository.count() == 0) {
            initProducts();
        }
        
        // 初始化默认用户，仅在用户表为空时
        if (userRepository.count() == 0) {
            initUsers();
        }
    }

    private void initCategories() {
        Category category1 = new Category();
        category1.setCategoryName("绿植花卉");
        categoryRepository.save(category1);

        Category category2 = new Category();
        category2.setCategoryName("园艺工具");
        categoryRepository.save(category2);

        Category category3 = new Category();
        category3.setCategoryName("庭院装饰");
        categoryRepository.save(category3);

        Category category4 = new Category();
        category4.setCategoryName("养护用品");
        categoryRepository.save(category4);
    }

    private void initProducts() {
        // 获取分类
        Category plantCategory = categoryRepository.findByCategoryName("绿植花卉").orElse(null);
        Category toolCategory = categoryRepository.findByCategoryName("园艺工具").orElse(null);
        Category decorCategory = categoryRepository.findByCategoryName("庭院装饰").orElse(null);
        Category careCategory = categoryRepository.findByCategoryName("养护用品").orElse(null);
        
        // 1. 多肉植物组合（绿植花卉）
        Product product1 = new Product();
        product1.setName("多肉植物组合");
        product1.setCategory(plantCategory);
        product1.setPrice(new BigDecimal("79.90"));
        product1.setStock(200);
        product1.setSpecifications("陶瓷花盆装，多种多肉组合，包含：玉露（晶莹剔透）、熊童子（毛茸茸叶片）、生石花（石头外观）、桃蛋（粉嫩圆润）、法师（优雅姿态）；尺寸：花盆直径12cm，高度10cm；养护：喜光耐旱，每周浇水1次，避免积水烂根");
        product1.setCareGuide("1. 光照：春秋冬放置明亮散射光处，夏季遮阴50%；2. 浇水：土干透浇透，夏季休眠期减少浇水，冬季控水；3. 温度：适宜15-25℃，冬季不低于5℃；4. 通风：保持良好通风，避免闷湿环境；5. 换盆：每1-2年换盆1次，使用透气性好的颗粒土。");
        product1.setImageUrl("/images/product/plant/succulents_main.jpg,/images/product/plant/succulents_1.jpg,/images/product/plant/succulents_2.jpg");
        productRepository.save(product1);

        // 2. 园艺修剪套装（园艺工具）
        Product product2 = new Product();
        product2.setName("园艺修剪套装");
        product2.setCategory(toolCategory);
        product2.setPrice(new BigDecimal("89.90"));
        product2.setStock(180);
        product2.setSpecifications("套装包含：修枝剪（碳钢刀片，剪径2cm）、园艺剪（直刃，长20cm）、手锯（折叠款，长30cm）、园艺手套（均码，防刺）、磨刀石（8cm3cm）；材质：主体碳钢，手柄防滑PP材质");
        product2.setCareGuide("1. 清洁：每次使用后用干布擦拭刀片，去除枝叶残渣；2. 防锈：每月涂抹1次防锈油（套装附赠），避免刀片生锈；3. 存放：放置干燥通风处，避免潮湿环境；4. 磨刀：刀片变钝时用附赠磨刀石沿刃口单向打磨，保持锋利；5. 使用：修枝剪剪细枝、园艺剪剪花茎、手锯锯粗枝，佩戴手套操作更安全。");
        product2.setImageUrl("/images/product/tool/pruning_main.jpg,/images/product/tool/pruning_1.jpg,/images/product/tool/pruning_2.jpg");
        productRepository.save(product2);

        // 3. 户外休闲桌椅（庭院装饰）
        Product product3 = new Product();
        product3.setName("户外休闲桌椅");
        product3.setCategory(decorCategory);
        product3.setPrice(new BigDecimal("599.90"));
        product3.setStock(30);
        product3.setSpecifications("桌子：直径80cm，高75cm，面板厚3cm；椅子：座高45cm，靠背高60cm，座宽40cm；材质：进口樟子松防腐木；重量：约25kg");
        product3.setCareGuide("1. 防腐保养：每月用木蜡油擦拭1次，增强防水防腐性；2. 清洁：用湿布擦拭表面灰尘，污渍可用中性清洁剂清洗，避免强酸强碱；3. 存放：雨季覆盖防水布，长期不用可移至室内，避免暴晒雨淋；4. 加固：每3个月检查一次螺丝，松动及时拧紧；5. 安装：参照说明书组装，放置于平整地面，单椅承重120kg，桌子80kg。");
        product3.setImageUrl("/images/product/decor/table_main.jpg,/images/product/decor/table_1.jpg,/images/product/decor/table_2.jpg");
        productRepository.save(product3);

        // 4. 有机肥料（养护用品）
        Product product4 = new Product();
        product4.setName("有机肥料");
        product4.setCategory(careCategory);
        product4.setPrice(new BigDecimal("39.90"));
        product4.setStock(250);
        product4.setSpecifications("重量：2kg/袋；成分： 纯羊粪发酵（含氮2.0%，磷1.5%，钾1.0%）；性状：颗粒状；pH值：6.5-7.0（中性）");
        product4.setCareGuide("1. 施肥方法：基肥每盆10-20g混入土中，追肥每盆5-10g撒施后浇水；2. 施肥时间：春秋生长季每月1次，夏冬休眠期停用；3. 比例：配土按1:10混合，液体肥按1:50稀释；4. 注意：避免直接接触根系，施后浇水促进吸收；5. 储存：密封防潮，阴凉通风处保存。");
        product4.setImageUrl("/images/product/care/fertilizer_main.jpg,/images/product/care/fertilizer_1.jpg,/images/product/care/fertilizer_2.jpg");
        productRepository.save(product4);

        // 5. 自动浇灌器（养护用品）
        Product product5 = new Product();
        product5.setName("自动浇灌器");
        product5.setCategory(careCategory);
        product5.setPrice(new BigDecimal("59.90"));
        product5.setStock(160);
        product5.setSpecifications("数量：4个/套；材质：食品级PP材质；储水容量：每个约500ml；出水量调节：1-15天续航；适配花盆口径：5-20cm");
        product5.setCareGuide("1. 使用方法：装满清水（可加营养液），出水管插入土壤5-8cm，旋转调节阀设置出水量，储水罐高于花盆放置；2. 清洁：每次使用后用清水冲洗内胆，避免水垢残留；3. 保养：避免阳光直射，防止材质老化；4. 检查：使用前疏通出水管，避免堵塞；5. 注意：不可装强酸强碱液体，仅适用于盆栽，外出前建议试调1天。");
        product5.setImageUrl("/images/product/care/waterer_main.jpg,/images/product/care/waterer_1.jpg,/images/product/care/waterer_2.jpg");
        productRepository.save(product5);

        // 6. LED植物生长灯（养护用品）
        Product product6 = new Product();
        product6.setName("LED植物生长灯");
        product6.setCategory(careCategory);
        product6.setPrice(new BigDecimal("129.90"));
        product6.setStock(80);
        product6.setSpecifications("功率：30W；光谱：全光谱（400-730nm）；线长：2m；调光：3档亮度（弱/中/强）；定时：3/6/12小时定时；适用面积：10");
        product6.setCareGuide("1. 使用：悬挂于植物上方20-30cm处，每日照射6-8小时，多肉上色选强光、育苗选中光、日常补光选弱光；2. 清洁：每月擦拭灯珠灰尘，避免影响光照；3. 散热：使用时保持通风，避免覆盖杂物；4. 花期：增加照射时长至8-10小时，调至强光档；5. 注意：避免接触水、勿直视灯珠，远离儿童防止触电。");
        product6.setImageUrl("/images/product/care/led_main.jpg,/images/product/care/led_2.jpg,/images/product/care/led_2.jpg");
        productRepository.save(product6);
    }

    private void initUsers() {
        User user = new User();
        user.setUsername("admin");
        user.setPassword("admin123");
        user.setPhoneNumber("13800138000");
        user.setMemberLevel("admin");
        userRepository.save(user);
    }
}