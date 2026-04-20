package com.name.babyBoss.ctrl;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 访问vue主页
 * SPA路由：所有非API请求都转发到index.html，由前端Vue Router处理
 */
@Controller
public class indexCtrl {

    @RequestMapping(value = {"/", "/index"})
    public String index() {
        return "index";
    }

    /**
     * SPA通配路由：匹配所有非API、非静态资源的路径
     * 前端Vue Router使用history模式，刷新页面时需要服务端返回index.html
     */
    @RequestMapping(value = "/{path:[^\\.]*}")
    public String forward() {
        return "index";
    }
}
