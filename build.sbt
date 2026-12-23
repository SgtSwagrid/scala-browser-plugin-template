import IdeSettings.packagePrefix
import com.alecdorrington.omnibrowser.plugin.OmnibrowserPlugin
import sbt._
import sbt.Keys._
import sbtunidoc.BaseUnidocPlugin.autoImport.*
import sbtunidoc.ScalaUnidocPlugin

ThisBuild / scalaVersion := "3.10.1"
ThisBuild / organization := "com.alecdorrington"

scalacOptions ++= Seq(
  "-explain",
  "-explain-types",
  "-explain-cyclic",

  // Enable new experimental features:
  "-language:experimental.subCases",
  "-language:experimental.multiSpreads",
  "-language:experimental.erasedDefinitions",

  // Enable preview features, such as relaxed lambda syntax:
  "-preview",
)

// Omnibrowser is built from source at this commit of its repository (see
// `Sources`), the one `project/plugins-browser-plugin.sbt` builds its sbt
// plugin at.
val omnibrowserCommit = "4e30bab110cbdeeab6794da6f59c6e9ca6df6af7"

def omnibrowser(id: String) = Sources.project(
  "SgtSwagrid/omnibrowser",
  omnibrowserCommit,
  id,
)

lazy val `scala-browser-plugin-template` = project
  .in(file("."))
  .enablePlugins(OmnibrowserPlugin, ScalaUnidocPlugin)
  .dependsOn(
    omnibrowser("omnibrowser-core"),
    omnibrowser("omnibrowser-testkit") % Test,
  )
  .settings(
    packagePrefix := "com.alecdorrington",
    libraryDependencies +=
      "org.typelevel" %% "munit-cats-effect" % "2.2.1" % Test,
    ScalaUnidoc / unidoc / scalacOptions ++= Seq(
      "-project",
      "Scala Browser Plugin Template",
    ),
  )
