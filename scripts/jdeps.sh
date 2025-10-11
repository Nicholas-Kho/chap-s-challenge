#!/usr/bin/env python3

import re
import subprocess
import json
import os

# Ensure output directory exists
os.makedirs("public", exist_ok=True)

# Run jdeps on your compiled classes
jdeps_output = subprocess.run(
    ["jdeps", "-v", "app/build/classes/java/main"],
    capture_output=True,
    text=True
).stdout

# Extract class-to-class dependencies using regex
pattern = r'(nz(?:\.[\w$]+)+)\s*->\s*(nz(?:\.[\w$]+)+)'
raw_edges = set(re.findall(pattern, jdeps_output))

# List of top-level packages we care about
TOP_PACKAGES = [
    "nz.ac.wgtn.swen225.lc.app",
    "nz.ac.wgtn.swen225.lc.domain",
    "nz.ac.wgtn.swen225.lc.persistency",
    "nz.ac.wgtn.swen225.lc.renderer",
    "nz.ac.wgtn.swen225.lc.recorder",
]

# Assign colors for each package
PACKAGE_COLORS = {
    "nz.ac.wgtn.swen225.lc.app": "#004225",
    "nz.ac.wgtn.swen225.lc.domain": "#6699cc",
    "nz.ac.wgtn.swen225.lc.persistency": "#8fbc8f",
    "nz.ac.wgtn.swen225.lc.renderer": "#cc0000",
    "nz.ac.wgtn.swen225.lc.recorder": "#330066",
}

# Determine which top-level package a class belongs to
def get_top_package(class_name):
    for pkg in TOP_PACKAGES:
        if class_name.startswith(pkg + "."):
            return pkg
    return None

# Build package-level edges, ignoring self-dependencies
pkg_edges = set()
for a, b in raw_edges:
    pa, pb = get_top_package(a), get_top_package(b)
    if pa and pb and pa != pb:
        pkg_edges.add((pa, pb))

# Map packages to node IDs
pkg_ids = {p: i for i, p in enumerate(TOP_PACKAGES)}

# Build nodes with labels and colors
nodes = [
    {
        "id": pkg_ids[p],
        "label": p,
        "color": PACKAGE_COLORS.get(p, "#cccccc"),
        "font": {"color": "white"}
    }
    for p in TOP_PACKAGES
]

# Build edges
edges = [{"from": pkg_ids[a], "to": pkg_ids[b]} for a, b in pkg_edges]

# Generate HTML visualization
html = f"""<!doctype html>
<html>
  <head>
    <meta charset="utf-8">
    <title>Package Dependency Graph</title>
    <script src="https://unpkg.com/vis-network/standalone/umd/vis-network.min.js"></script>
    <link
      href="https://unpkg.com/vis-network/styles/vis-network.min.css"
      rel="stylesheet"
      type="text/css"
    />
    <style>
      html, body {{ height: 100%; margin: 0; background: #111; }}
      #mynetwork {{ width: 100%; height: 100vh; }}
    </style>
  </head>
  <body>
    <div id="mynetwork"></div>
    <script>
      const nodes = new vis.DataSet({json.dumps(nodes, indent=2)});
      const edges = new vis.DataSet({json.dumps(edges, indent=2)});

      const container = document.getElementById("mynetwork");
      const data = {{ nodes, edges }};
      const options = {{
        edges: {{
          arrows: {{
            to: {{ enabled: true, scaleFactor: 1.2 }},
          }},
          color: {{ color: "#999", highlight: "#fff" }},
          smooth: false,
        }},
        nodes: {{
          shape: "box",
          borderWidth: 2,
          shadow: true,
        }},
        physics: {{
          enabled: true,
          barnesHut: {{ springLength: 250 }},
        }},
        layout: {{ improvedLayout: true }},
      }};

      new vis.Network(container, data, options);
    </script>
  </body>
</html>
"""

# Write the HTML file
with open("public/index.html", "w") as f:
    f.write(html)
