<%Servlets.setCharacterEncoding(request, response);%>

<%-- Portada de unox2ia. Los textos están en i18n/unox2ia-messages_es.properties (claves portada_*) --%>

<%@include file="../xava/imports.jsp"%>

<%@page import="org.openxava.web.servlets.Servlets"%>
<%@page import="org.openxava.application.meta.MetaApplications"%>
<%@page import="org.openxava.application.meta.MetaApplication"%>
<%@page import="org.openxava.util.Locales"%>

<%
MetaApplication metaApplication = MetaApplications.getMainMetaApplication();
Locales.setCurrent(request);
String oxVersion = org.openxava.controller.ModuleManager.getVersion();
String title = (String) request.getAttribute("naviox.pageTitle");
if (title == null) title = metaApplication.getLabel();
String contexto = request.getContextPath();
%>

<!DOCTYPE html>
<html lang="es">
<head>
	<meta charset="UTF-8">
	<title><%=title%></title>
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<link rel="icon" href="<%=contexto%>/xava/images/favicon.ico">
	<link rel="stylesheet" href="<%=contexto%>/xava/style/materialdesignicons.css?ox=<%=oxVersion%>">
	<link rel="stylesheet" href="<%=contexto%>/estilos/portada.css?v=<%=new java.io.File(application.getRealPath("/estilos/portada.css")).lastModified()%>">
</head>

<body class="portada">

<header class="portada-barra">
	<span class="portada-marca"><i class="mdi mdi-soccer"></i> <%=metaApplication.getLabel()%></span>
	<a class="portada-barra-entrar" href="<%=contexto%>/m/SignIn"><xava:label key="SignIn"/></a>
</header>

<main>
	<section class="portada-hero">
		<p class="portada-antetitulo"><xava:message key="portada_antetitulo"/></p>
		<h1><xava:message key="portada_titulo"/></h1>
		<p class="portada-subtitulo"><%=metaApplication.getDescription()%></p>
		<a class="portada-boton" href="<%=contexto%>/m/SignIn">
			<xava:message key="portada_entrar"/> <i class="mdi mdi-arrow-right"></i>
		</a>
	</section>

	<section class="portada-tarjetas">
		<article class="portada-tarjeta">
			<i class="mdi mdi-calendar-month-outline"></i>
			<h2><xava:message key="portada_jornadas_titulo"/></h2>
			<p><xava:message key="portada_jornadas_texto"/></p>
		</article>
		<article class="portada-tarjeta">
			<i class="mdi mdi-chart-box-outline"></i>
			<h2><xava:message key="portada_datos_titulo"/></h2>
			<p><xava:message key="portada_datos_texto"/></p>
		</article>
		<article class="portada-tarjeta">
			<i class="mdi mdi-robot-outline"></i>
			<h2><xava:message key="portada_ia_titulo"/></h2>
			<p><xava:message key="portada_ia_texto"/></p>
		</article>
	</section>
</main>

<footer class="portada-pie"><xava:message key="portada_pie"/></footer>

</body>
</html>
