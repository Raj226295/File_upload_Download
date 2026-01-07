<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head>
<title>File Upload & Download</title>
</head>
<body>

<h2>Upload File</h2>




<form action="Upload" method="post" enctype="multipart/form-data">
<input type="file" name="file">
<input type="submit" value="Upload">

</form>
<h2>Download File</h2>
<a href="Download"> View & download file</a>

</body>
</html>
