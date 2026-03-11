package com.cl.controller;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.*;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

import com.cl.utils.ValidatorUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.cl.annotation.IgnoreAuth;
import com.cl.annotation.SysLog;

import com.cl.entity.YishengyuyueEntity;
import com.cl.entity.view.YishengyuyueView;
import com.cl.entity.SyslogEntity;
import com.cl.entity.JiuzhentongzhiEntity;

import com.cl.service.YishengyuyueService;
import com.cl.service.TokenService;
import com.cl.service.SyslogService;
import com.cl.service.JiuzhentongzhiService;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.utils.MPUtil;
import com.cl.utils.MapUtils;
import com.cl.utils.CommonUtil;

/**
 * 医生预约
 * 后端接口
 * @author 
 * @email 
 * @date 2025-03-27 15:44:15
 */
@RestController
@RequestMapping("/yishengyuyue")
public class YishengyuyueController {
    @Autowired
    private YishengyuyueService yishengyuyueService;

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private SyslogService syslogService;









    /**
     * 后台列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,YishengyuyueEntity yishengyuyue,
                                                                                                                                            HttpServletRequest request){
                    String tableName = request.getSession().getAttribute("tableName").toString();
                                                                        if(tableName.equals("yisheng")) {
                    yishengyuyue.setYishengzhanghao((String)request.getSession().getAttribute("username"));
                                    }
                                                                                                                                        if(tableName.equals("yonghu")) {
                    yishengyuyue.setZhanghao((String)request.getSession().getAttribute("username"));
                                    }
                                                                                                                                                                                EntityWrapper<YishengyuyueEntity> ew = new EntityWrapper<YishengyuyueEntity>();
                                                                                                                                                                                                                        
        
        
        PageUtils page = yishengyuyueService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, yishengyuyue), params), params));
        return R.ok().put("data", page);
    }







    /**
     * 前端列表
     */
	@IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,YishengyuyueEntity yishengyuyue,
		HttpServletRequest request){
        EntityWrapper<YishengyuyueEntity> ew = new EntityWrapper<YishengyuyueEntity>();

		PageUtils page = yishengyuyueService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, yishengyuyue), params), params));
        return R.ok().put("data", page);
    }

	/**
     * 列表
     */
    @RequestMapping("/lists")
    public R list( YishengyuyueEntity yishengyuyue){
       	EntityWrapper<YishengyuyueEntity> ew = new EntityWrapper<YishengyuyueEntity>();
      	ew.allEq(MPUtil.allEQMapPre( yishengyuyue, "yishengyuyue")); 
        return R.ok().put("data", yishengyuyueService.selectListView(ew));
    }

	 /**
     * 查询
     */
    @RequestMapping("/query")
    public R query(YishengyuyueEntity yishengyuyue){
        EntityWrapper< YishengyuyueEntity> ew = new EntityWrapper< YishengyuyueEntity>();
 		ew.allEq(MPUtil.allEQMapPre( yishengyuyue, "yishengyuyue")); 
		YishengyuyueView yishengyuyueView =  yishengyuyueService.selectView(ew);
		return R.ok("查询医生预约成功").put("data", yishengyuyueView);
    }
	
    /**
     * 后端详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        YishengyuyueEntity yishengyuyue = yishengyuyueService.selectById(id);
		yishengyuyue = yishengyuyueService.selectView(new EntityWrapper<YishengyuyueEntity>().eq("id", id));
        return R.ok().put("data", yishengyuyue);
    }

    /**
     * 前端详情
     */
	@IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        YishengyuyueEntity yishengyuyue = yishengyuyueService.selectById(id);
		yishengyuyue = yishengyuyueService.selectView(new EntityWrapper<YishengyuyueEntity>().eq("id", id));
        return R.ok().put("data", yishengyuyue);
    }
    



    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    /**
     * 后端保存
     */
    @RequestMapping("/save")
    @SysLog("新增医生预约")
    public R save(@RequestBody YishengyuyueEntity yishengyuyue, HttpServletRequest request){
    	//ValidatorUtils.validateEntity(yishengyuyue);
        yishengyuyueService.insert(yishengyuyue);
        // 预约成功后立即发送所有后续提醒
        sendAllNotifications(yishengyuyue);
        return R.ok();
    }
    
    /**
     * 前端保存
     */
    @SysLog("新增医生预约")
    @RequestMapping("/add")
    public R add(@RequestBody YishengyuyueEntity yishengyuyue, HttpServletRequest request){
    	//ValidatorUtils.validateEntity(yishengyuyue);
        yishengyuyueService.insert(yishengyuyue);
        // 预约成功后立即发送所有后续提醒
        sendAllNotifications(yishengyuyue);
        return R.ok();
    }

    /**
     * 发送所有后续提醒
     */
    private void sendAllNotifications(YishengyuyueEntity yishengyuyue) {
        // 创建就诊通知
        JiuzhentongzhiEntity notification = new JiuzhentongzhiEntity();
        notification.setTongzhibianhao("TZ" + System.currentTimeMillis());
        notification.setYishengzhanghao(yishengyuyue.getYishengzhanghao());
        notification.setDianhua(yishengyuyue.getDianhua());
        notification.setJiuzhenshijian(yishengyuyue.getYuyueshijian());
        notification.setTongzhishijian(new Date());
        notification.setZhanghao(yishengyuyue.getZhanghao());
        notification.setShouji(yishengyuyue.getShouji());
        notification.setTongzhibeizhu("预约成功，您的就诊时间为：" + yishengyuyue.getYuyueshijian());
        
        // 保存通知
        jiuzhentongzhiService.insert(notification);
        
        // 模拟发送通知（实际项目中可能需要调用短信、邮件等服务）
        boolean sendSuccess = sendNotification(notification);
        
        if (!sendSuccess) {
            // 记录发送失败的通知到系统日志
            SyslogEntity syslog = new SyslogEntity();
            syslog.setUsername("system");
            syslog.setOperation("通知发送失败");
            syslog.setMethod("sendAllNotifications");
            syslog.setParams("通知编号：" + notification.getTongzhibianhao() + "，用户账号：" + notification.getZhanghao());
            syslog.setTime(0L);
            syslog.setIp("127.0.0.1");
            syslogService.insert(syslog);
            
            // 启动重试机制
            new Thread(() -> {
                retrySendNotification(notification, 1);
            }).start();
        }
    }

    /**
     * 发送通知
     */
    private boolean sendNotification(JiuzhentongzhiEntity notification) {
        // 模拟发送通知的逻辑
        // 实际项目中可能需要调用短信、邮件等服务
        // 这里模拟发送失败的情况，以便测试系统日志记录功能
        // return true;
        
        // 模拟发送失败
        System.out.println("模拟通知发送失败：" + notification.getTongzhibianhao());
        return false;
    }

    /**
     * 重试发送通知
     */
    private void retrySendNotification(JiuzhentongzhiEntity notification, int retryCount) {
        if (retryCount > 3) {
            // 重试次数超过限制，记录到系统日志
            SyslogEntity syslog = new SyslogEntity();
            syslog.setUsername("system");
            syslog.setOperation("通知发送重试失败");
            syslog.setMethod("retrySendNotification");
            syslog.setParams("通知编号：" + notification.getTongzhibianhao() + "，用户账号：" + notification.getZhanghao());
            syslog.setTime(0L);
            syslog.setIp("127.0.0.1");
            syslogService.insert(syslog);
            return;
        }
        
        // 等待一段时间后重试
        try {
            Thread.sleep(1000 * retryCount);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        // 重新发送通知
        boolean sendSuccess = sendNotification(notification);
        if (!sendSuccess) {
            // 继续重试
            retrySendNotification(notification, retryCount + 1);
        } else {
            // 发送成功，记录到系统日志
            SyslogEntity syslog = new SyslogEntity();
            syslog.setUsername("system");
            syslog.setOperation("通知发送重试成功");
            syslog.setMethod("retrySendNotification");
            syslog.setParams("通知编号：" + notification.getTongzhibianhao() + "，用户账号：" + notification.getZhanghao());
            syslog.setTime(0L);
            syslog.setIp("127.0.0.1");
            syslogService.insert(syslog);
        }
    }



    /**
     * 修改
     */
    @RequestMapping("/update")
    @Transactional
    @SysLog("修改医生预约")
    public R update(@RequestBody YishengyuyueEntity yishengyuyue, HttpServletRequest request){
        //ValidatorUtils.validateEntity(yishengyuyue);
        yishengyuyueService.updateById(yishengyuyue);//全部更新
        return R.ok();
    }

    /**
     * 审核
     */
    @RequestMapping("/shBatch")
    @Transactional
    @SysLog("审核医生预约")
    public R update(@RequestBody Long[] ids, @RequestParam String sfsh, @RequestParam String shhf){
        List<YishengyuyueEntity> list = new ArrayList<YishengyuyueEntity>();
        for(Long id : ids) {
            YishengyuyueEntity yishengyuyue = yishengyuyueService.selectById(id);
            yishengyuyue.setSfsh(sfsh);
            yishengyuyue.setShhf(shhf);
            list.add(yishengyuyue);
        }
        yishengyuyueService.updateBatchById(list);
        return R.ok();
    }


    

    /**
     * 删除
     */
    @RequestMapping("/delete")
    @SysLog("删除医生预约")
    public R delete(@RequestBody Long[] ids){
        yishengyuyueService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
    
	





    /**
     * （按值统计）
     */
    @RequestMapping("/value/{xColumnName}/{yColumnName}")
    public R value(@PathVariable("yColumnName") String yColumnName, @PathVariable("xColumnName") String xColumnName,HttpServletRequest request) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("xColumn", MPUtil.camelToSnake(xColumnName));
        params.put("yColumn", MPUtil.camelToSnake(yColumnName));
        EntityWrapper<YishengyuyueEntity> ew = new EntityWrapper<YishengyuyueEntity>();
		String tableName = request.getSession().getAttribute("tableName").toString();
		if(tableName.equals("yisheng")) {
            ew.eq("yishengzhanghao", (String)request.getSession().getAttribute("username"));
		}
		if(tableName.equals("yonghu")) {
            ew.eq("zhanghao", (String)request.getSession().getAttribute("username"));
		}
        List<Map<String, Object>> result = MPUtil.snakeListToCamel(yishengyuyueService.selectValue(params, ew));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for(Map<String, Object> m : result) {
            for(String k : m.keySet()) {
                if(m.get(k) instanceof Date) {
                    m.put(k, sdf.format((Date)m.get(k)));
                }
            }
        }

        Collections.sort(result, (map1, map2) -> {
            // 假设 total 总是存在并且是数值类型
            Number total1 = (Number) map1.get("total");
            Number total2 = (Number) map2.get("total");
            if(total1==null)
            {
                total1 = 0;
            }
            if(total2==null)
            {
                total2 = 0;
            }
            String order = request.getParameter("order");
            if(StringUtils.isNotBlank(order)&&order.equals("desc")){
                return Double.compare(total2.doubleValue(), total1.doubleValue());
            }
            return Double.compare(total1.doubleValue(), total2.doubleValue());
        });

        return R.ok().put("data", result);
    }

    /**
     * （按值统计(多)）
     */
    @RequestMapping("/valueMul/{xColumnName}")
    public R valueMul(@PathVariable("xColumnName") String xColumnName,@RequestParam String yColumnNameMul, HttpServletRequest request) {
        String[] yColumnNames = MPUtil.camelToSnake(yColumnNameMul).split(",");
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("xColumn", MPUtil.camelToSnake(xColumnName));
        List<List<Map<String, Object>>> result2 = new ArrayList<List<Map<String,Object>>>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        EntityWrapper<YishengyuyueEntity> ew = new EntityWrapper<YishengyuyueEntity>();
        String tableName = request.getSession().getAttribute("tableName").toString();
        if(tableName.equals("yisheng")) {
            ew.eq("yishengzhanghao", (String)request.getSession().getAttribute("username"));
        }
        if(tableName.equals("yonghu")) {
            ew.eq("zhanghao", (String)request.getSession().getAttribute("username"));
        }
        for(int i=0;i<yColumnNames.length;i++) {
            params.put("yColumn", yColumnNames[i]);
            List<Map<String, Object>> result = MPUtil.snakeListToCamel(yishengyuyueService.selectValue(params, ew));
            for(Map<String, Object> m : result) {
                for(String k : m.keySet()) {
                    if(m.get(k) instanceof Date) {
                        m.put(k, sdf.format((Date)m.get(k)));
                    }
                }
            }
            result2.add(result);
        }
        return R.ok().put("data", result2);
    }

    /**
     * （按值统计）时间统计类型
     */
    @RequestMapping("/value/{xColumnName}/{yColumnName}/{timeStatType}")
    public R valueDay(@PathVariable("yColumnName") String yColumnName, @PathVariable("xColumnName") String xColumnName, @PathVariable("timeStatType") String timeStatType,HttpServletRequest request) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("xColumn", MPUtil.camelToSnake(xColumnName));
        params.put("yColumn", MPUtil.camelToSnake(yColumnName));
        params.put("timeStatType", timeStatType);
        EntityWrapper<YishengyuyueEntity> ew = new EntityWrapper<YishengyuyueEntity>();
        String tableName = request.getSession().getAttribute("tableName").toString();
        if(tableName.equals("yisheng")) {
            ew.eq("yishengzhanghao", (String)request.getSession().getAttribute("username"));
        }
        if(tableName.equals("yonghu")) {
            ew.eq("zhanghao", (String)request.getSession().getAttribute("username"));
        }
        List<Map<String, Object>> result = MPUtil.snakeListToCamel(yishengyuyueService.selectTimeStatValue(params, ew));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for(Map<String, Object> m : result) {
            for(String k : m.keySet()) {
                if(m.get(k) instanceof Date) {
                    m.put(k, sdf.format((Date)m.get(k)));
                }
            }
        }
        return R.ok().put("data", result);
    }

    /**
     * （按值统计）时间统计类型(多)
     */
    @RequestMapping("/valueMul/{xColumnName}/{timeStatType}")
    public R valueMulDay(@PathVariable("xColumnName") String xColumnName, @PathVariable("timeStatType") String timeStatType,@RequestParam String yColumnNameMul,HttpServletRequest request) {
        String[] yColumnNames = MPUtil.camelToSnake(yColumnNameMul).split(",");
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("xColumn", xColumnName);
        params.put("timeStatType", timeStatType);
        List<List<Map<String, Object>>> result2 = new ArrayList<List<Map<String,Object>>>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        EntityWrapper<YishengyuyueEntity> ew = new EntityWrapper<YishengyuyueEntity>();
        String tableName = request.getSession().getAttribute("tableName").toString();
        if(tableName.equals("yisheng")) {
            ew.eq("yishengzhanghao", (String)request.getSession().getAttribute("username"));
        }
        if(tableName.equals("yonghu")) {
            ew.eq("zhanghao", (String)request.getSession().getAttribute("username"));
        }
        for(int i=0;i<yColumnNames.length;i++) {
            params.put("yColumn", yColumnNames[i]);
            List<Map<String, Object>> result = MPUtil.snakeListToCamel(yishengyuyueService.selectTimeStatValue(params, ew));
            for(Map<String, Object> m : result) {
                for(String k : m.keySet()) {
                    if(m.get(k) instanceof Date) {
                        m.put(k, sdf.format((Date)m.get(k)));
                    }
                }
            }
            result2.add(result);
        }
        return R.ok().put("data", result2);
    }

    /**
     * 分组统计
     */
    @RequestMapping("/group/{columnName}")
    public R group(@PathVariable("columnName") String columnName,HttpServletRequest request) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("column", MPUtil.camelToSnake(columnName));
        EntityWrapper<YishengyuyueEntity> ew = new EntityWrapper<YishengyuyueEntity>();
        String tableName = request.getSession().getAttribute("tableName").toString();
        if(tableName.equals("yisheng")) {
            ew.eq("yishengzhanghao", (String)request.getSession().getAttribute("username"));
        }
        if(tableName.equals("yonghu")) {
            ew.eq("zhanghao", (String)request.getSession().getAttribute("username"));
        }
        List<Map<String, Object>> result = MPUtil.snakeListToCamel(yishengyuyueService.selectGroup(params, ew));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for(Map<String, Object> m : result) {
            for(String k : m.keySet()) {
                if(m.get(k) instanceof Date) {
                    m.put(k, sdf.format((Date)m.get(k)));
                }
            }
        }
        return R.ok().put("data", result);
    }




    /**
     * 总数量
     */
    @RequestMapping("/count")
    public R count(@RequestParam Map<String, Object> params,YishengyuyueEntity yishengyuyue, HttpServletRequest request){
        String tableName = request.getSession().getAttribute("tableName").toString();
        if(tableName.equals("yisheng")) {
            yishengyuyue.setYishengzhanghao((String)request.getSession().getAttribute("username"));
        }
        if(tableName.equals("yonghu")) {
            yishengyuyue.setZhanghao((String)request.getSession().getAttribute("username"));
        }
        EntityWrapper<YishengyuyueEntity> ew = new EntityWrapper<YishengyuyueEntity>();
        int count = yishengyuyueService.selectCount(MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, yishengyuyue), params), params));
        return R.ok().put("data", count);
    }



}
