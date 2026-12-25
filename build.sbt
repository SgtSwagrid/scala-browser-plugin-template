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
val omnibrowserCommit = "891542bbad3abf1c9d93902d0e927641a5926eff"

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
    // sbt already names the project to Scaladoc, after its artifact, so that
    // name is replaced: an option given twice is warned of.
    ScalaUnidoc / unidoc / scalacOptions ~= { options =>
      val (before, after) = options.span(_ != "-project")
      before ++ Seq(
        "-project",
        "Scala Browser Plugin Template",
      ) ++ after.drop(2)
    },
  )
