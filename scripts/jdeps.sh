#!/usr/bin/env python3

import re, subprocess, json
import os
os.makedirs("public", exist_ok=True)
t = subprocess.run( ["jdeps", "-v", "app/build/classes/java/main"], capture_output=True, text=True).stdout
e = set(re.findall(r'(nz(?:\.[\w$]+)+)\s*->\s*(nz(?:\.[\w$]+)+)', t))
n = sorted({x for a in e for x in a})
m = {x: i for i, x in enumerate(n)}
nodes = [{"id": m[x], "label": x} for x in n]
edges = [{"from": m[a], "to": m[b]} for a, b in e]

h = f"""<!doctype html>
<html>
  <head>
    <meta charset="utf-8">
    <title>Dependency graph</title>
    <script src="https://unpkg.com/vis-network/standalone/umd/vis-network.min.js"></script>
    <style>
      html, body {{ height: 100%; margin: 0; }}
      #mynetwork {{ width: 100%; height: 100vh; }}
    </style>
  </head>
  <body>
    <div id="mynetwork"></div>
    <script>
      const nodes = new vis.DataSet({json.dumps(nodes, indent=2)});
      const edges = new vis.DataSet({json.dumps(edges, indent=2)});
      new vis.Network(
        document.getElementById("mynetwork"),
        {{ nodes, edges }},
        {{
          edges: {{ arrows: "to" }},
          physics: {{
            barnesHut: {{
              springLength: 250
            }}
          }}
        }}
      );
    </script>
  </body>
</html>
"""

with open("public/Dependencies.html", "w") as f:
    f.write(h)
