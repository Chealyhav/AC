<%--
  Created by IntelliJ IDEA.
  User: Hav
  Date: 4/22/2025
  Time: 11:04 上午
  To change this template use File | Settings | File Templates.
--%>
<%@ include file="/WEB-INF/views/layout/header.jsp" %>

<div class="container">
    <%@ include file="/WEB-INF/views/layout/sidebar.jsp" %>

    <main class="content">
        <jsp:include page="${body}" />
    </main>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jsp" %>
<%--<%@ include file="layout/scripts.jsp" %>--%>