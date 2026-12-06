# SearchEngine HTTP API

The examples assume the application is deployed at the root of local Tomcat on port 8080. URL-encode query parameters when making requests.

| Method and path | Query parameters | Response body |
| --- | --- | --- |
| GET /search | Required **q**. Optional **cc**, **idx**, and **img**. | An object with **idx**, **isLast**, and **data**. Web entries contain **link**, **content**, and **title**. With **img=on**, entries contain **link** and **description**. |
| GET /suggestion | Required **input**. | An array of suggestion strings from the configured suggestion store. |
| GET /trends | Required **cc**, the country code. | An array of objects with a name in **value** and the number of occurrences in **count**. |

When **isLast** is false, send **idx** back with the same query and search mode to get the next page. The index refers to pagination state in the running application.

~~~bash
curl --get --data-urlencode "q=astronomy" http://localhost:8080/search
curl --get --data-urlencode "q=astronomy" --data-urlencode "img=on" http://localhost:8080/search
curl --get --data-urlencode "input=astro" http://localhost:8080/suggestion
curl --get --data-urlencode "cc=MA" http://localhost:8080/trends
~~~

A request that these handlers cannot parse returns the following JSON body.

~~~json
{"status": "error", "msg": "Couldn't parse the query"}
~~~

The mapped POST /voice handler currently returns an empty body apart from a newline. Voice transcription is a placeholder.
