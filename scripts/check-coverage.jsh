double checkCoverage(String module) {
  double coverage = 0.0;

  var totalStart = "<td>Total</td>";
  var resultStart = "<td class=\"ctr2\">";
  var resultEnd = "%</td>";

  var modulePath = module;
  if (!module.isBlank()) {
    modulePath += "/";
  }
  try {
    var path = Paths.get("packages/releng/backend/sirius-components-test-coverage/target/site/jacoco-aggregate/" + modulePath + "index.html");
    var optionalLine = Files.readAllLines(path).stream().filter(line -> line.contains(totalStart)).findFirst();
    if (optionalLine.isPresent()) {
      var line = optionalLine.get();
      var totalIndex = line.indexOf(totalStart);
      var startIndex = line.indexOf(resultStart, totalIndex);
      var endIndex = line.indexOf(resultEnd, startIndex);
      var result = line.substring(startIndex + resultStart.length(), endIndex);
      var resultToParse = result.replaceAll("\\p{Z}","").trim();

      coverage = Double.parseDouble(resultToParse);
    }
  } catch (IOException exception) {
    System.out.println(exception.getMessage());
  }
  return coverage;
}

record ModuleCoverage(String moduleName, double expectedCoverage) {}
var moduleCoverageData = List.of(
  new ModuleCoverage("sirius-components-annotations", 0.0),
  new ModuleCoverage("sirius-components-annotations-spring", 0.0),
  new ModuleCoverage("sirius-components-browser-graphql", 100.0),
  new ModuleCoverage("sirius-components-collaborative-browser", 98.0),
  new ModuleCoverage("sirius-components-representations", 82.0),
  new ModuleCoverage("sirius-components-core", 81.0),
  new ModuleCoverage("sirius-components-collaborative", 89.0),
  new ModuleCoverage("sirius-components-graphql-api", 62.0),
  new ModuleCoverage("sirius-components-datatree", 100.0),
  new ModuleCoverage("sirius-components-charts", 84.0),
  new ModuleCoverage("sirius-components-collaborative-charts", 77.0),
  new ModuleCoverage("sirius-components-diagrams", 92.0),
  new ModuleCoverage("sirius-components-collaborative-diagrams", 89.0),
  new ModuleCoverage("sirius-components-diagrams-graphql", 80.0),
  new ModuleCoverage("sirius-components-gantt", 91.0),
  new ModuleCoverage("sirius-components-collaborative-gantt", 86.0),
  new ModuleCoverage("sirius-components-gantt-graphql", 91.0),
  new ModuleCoverage("sirius-components-deck", 90.0),
  new ModuleCoverage("sirius-components-collaborative-deck", 56.0),
  new ModuleCoverage("sirius-components-deck-graphql", 61.0),
  new ModuleCoverage("sirius-components-forms", 86.0),
  new ModuleCoverage("sirius-components-collaborative-forms", 92.0),
  new ModuleCoverage("sirius-components-forms-graphql", 85.0),
  new ModuleCoverage("sirius-components-widget-reference", 86.0),
  new ModuleCoverage("sirius-components-collaborative-widget-reference", 86.0),
  new ModuleCoverage("sirius-components-widget-reference-graphql", 55.0),
  new ModuleCoverage("sirius-components-formdescriptioneditors", 77.0),
  new ModuleCoverage("sirius-components-collaborative-formdescriptioneditors", 87.0),
  new ModuleCoverage("sirius-components-formdescriptioneditors-graphql", 59.0),
  new ModuleCoverage("sirius-components-trees", 91.0),
  new ModuleCoverage("sirius-components-collaborative-trees", 90.0),
  new ModuleCoverage("sirius-components-trees-graphql", 99.0),
  new ModuleCoverage("sirius-components-tables", 93.0),
  new ModuleCoverage("sirius-components-collaborative-tables", 94.0),
  new ModuleCoverage("sirius-components-tables-graphql", 100.0),
  new ModuleCoverage("sirius-components-selection", 94.0),
  new ModuleCoverage("sirius-components-collaborative-selection", 99.0),
  new ModuleCoverage("sirius-components-selection-graphql", 100.0),
  new ModuleCoverage("sirius-components-validation", 87.0),
  new ModuleCoverage("sirius-components-collaborative-validation", 83.0),
  new ModuleCoverage("sirius-components-validation-graphql", 100.0),
  new ModuleCoverage("sirius-components-palette", 100.0),
  new ModuleCoverage("sirius-components-portals", 78.0),
  new ModuleCoverage("sirius-components-collaborative-portals", 94.0),
  new ModuleCoverage("sirius-components-portals-graphql", 100.0),
  new ModuleCoverage("sirius-components-interpreter", 91.0),
  new ModuleCoverage("sirius-components-emf", 86.0),
  new ModuleCoverage("sirius-components-graphql", 53.0),
  new ModuleCoverage("sirius-components-web", 54.0),
  new ModuleCoverage("sirius-components-domain", 73.0),
  new ModuleCoverage("sirius-components-domain-edit", 62.0),
  new ModuleCoverage("sirius-components-domain-emf", 98.0),
  new ModuleCoverage("sirius-components-view", 64.0),
  new ModuleCoverage("sirius-components-view-edit", 50.0),
  new ModuleCoverage("sirius-components-view-diagram", 61.0),
  new ModuleCoverage("sirius-components-view-diagram-edit", 38.0),
  new ModuleCoverage("sirius-components-view-form", 46.0),
  new ModuleCoverage("sirius-components-view-form-edit", 3.0),
  new ModuleCoverage("sirius-components-widget-reference-view", 35.0),
  new ModuleCoverage("sirius-components-widget-reference-view-edit", 2.0),
  new ModuleCoverage("sirius-components-view-gantt", 63.0),
  new ModuleCoverage("sirius-components-view-gantt-edit", 37.0),
  new ModuleCoverage("sirius-components-view-deck", 50.0),
  new ModuleCoverage("sirius-components-view-deck-edit", 27.0),
  new ModuleCoverage("sirius-components-view-tree", 57.0),
  new ModuleCoverage("sirius-components-view-tree-edit", 16.0),
  new ModuleCoverage("sirius-components-view-emf", 82.0),
  new ModuleCoverage("sirius-components-view-builder", 72.0),
  new ModuleCoverage("sirius-components-task", 37.0),
  new ModuleCoverage("sirius-components-task-edit", 4.0),
  new ModuleCoverage("sirius-components-view-diagram-customnodes", 50.0),
  new ModuleCoverage("sirius-components-view-diagram-customnodes-edit", 70.0),
  new ModuleCoverage("sirius-web-domain", 91.0),
  new ModuleCoverage("sirius-web-core-domain", 10.0),
  new ModuleCoverage("sirius-web-projects-infrastructure", 0.0),
  new ModuleCoverage("sirius-web-projects-domain", 0.0),
  new ModuleCoverage("sirius-web-library-domain", 10.0),
  new ModuleCoverage("sirius-web-images-domain", 10.0),
  new ModuleCoverage("sirius-web-projects-images-domain", 10.0),
  new ModuleCoverage("sirius-web-application", 90.0),
  new ModuleCoverage("sirius-web-infrastructure", 86.0),
  new ModuleCoverage("sirius-web-starter", 96.0),
  new ModuleCoverage("sirius-web", 37.0)
);

void display(String module, double coverage, double expected) {
  var status = "";
  if (coverage == expected) {
    status = "OK";
  } else if (coverage < expected) {
    status = "more tests are required";
  } else if (coverage > expected) {
    status = "update expected code coverage";
  }

  System.out.format("%-60s%10.2f%10.2f%35s", module, coverage, expected, status);
  System.out.println();
}

// Log the most important code coverage metrics
System.out.println("####################################################################################################################");
System.out.println("#############################################                          #############################################");
System.out.println("#############################################   Code Coverage Results  #############################################");
System.out.println("#############################################                          #############################################");
System.out.println("####################################################################################################################");
System.out.println();
System.out.format("%-60s%10s%10s%35s", "Module", "Coverage", "Expected", "Status");
System.out.println();


// Check global code coverage
double global = checkCoverage("");
double expectedGlobalCoverage = 71.0;
boolean isValidCoverage = global >= expectedGlobalCoverage;
display("total", global, expectedGlobalCoverage);

for (var moduleCoverage: moduleCoverageData) {
  var coverage = checkCoverage(moduleCoverage.moduleName());
  display(moduleCoverage.moduleName(), coverage, moduleCoverage.expectedCoverage());
  isValidCoverage = isValidCoverage && coverage >= moduleCoverage.expectedCoverage();
}

/exit isValidCoverage ? 0 : 1
