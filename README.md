# lib-patterns

Team33 Patterns Library Collection

## Home

https://www.team33.de/dev/patterns/2.x

## Requires

Java 17 or later

## Artifacts

### Featured, work in progress

* patterns-bom (Team33 Patterns Library BOM)
* patterns-lib (Team33 Patterns Library)
  * json-charon (Team33 JSON Library - Edition "charon")

### Drafts - not deployed, not featured

* patterns-drafts (Team33 Patterns Drafts)
  * concept-alpha (Misc ideas, concepts and drafts)
  * arbitrary-tyche (Team33 Arbitrary Library - Edition "tyche")
  * beans-hermes (Team33 JavaBeans Library - Edition "hermes")
  * json-triton (Team33 JSON Library - Edition "triton")
  * math-my (Team33 Math Library - Edition "my")

### Still Featured

* (patterns-lib - previous releases)
  * arbitrary-mimas (Team33 Arbitrary Library - Edition "mimas") - 2.11.0
  * building-anthe (Team33 Building Library - Edition "anthe") - 2.8.0
  * building-elara (Team33 Building Library - Edition "elara") - 2.10.2
  * collection-ceres (Team33 Collection Library - Edition "ceres") - 2.8.0
  * collection-mneme (Team33 Collection Library - Edition "mneme") - 2.13.0
  * config-eunomia (Team33 Config Library - Edition "eunomia") - 2.12.0
  * decision-thyone (Team33 Decision Library - Edition "thyone") - 2.8.1
  * enums-pan (Team33 Enums Library - Edition "pan") - 2.8.1
  * exceptional-dione (Team33 Exceptional Library - Edition "dione") - 2.8.1
  * execution-metis (Team33 Execution Library - Edition "metis") - 2.7.0
  * expiry-tethys (Team33 Expiration Library - Edition "tethys") - 2.7.2
  * files-pluto (Team33 Files Library - Edition "pluto") - 2.10.1
  * files-styx (Team33 Files Library - Edition "styx") - 2.10.1
  * hashing-pandia (Team33 Hashing Library - Edition "pandia") - 2.7.2
  * io-thalassa (Team33 IO Library Aggregate - Edition "thalassa") - 2.10.1
  * io-thalassa-base (Team33 IO Library - Edition "thalassa") - 2.10.1
  * io-thalassa-records (Team33 RecordIO Library - Edition "thalassa") - 2.10.1
  * lazy-janus (Team33 Lazy Initialization Library - Edition "janus") - 2.9.0
  * matching-rhea (Team33 Pattern Matching Library - Edition "rhea") - 2.7.0
  * pooling-ariel (Team33 Pooling Library - Edition "ariel") - 2.7.0
  * predicates-aletheia (Team33 Predicates Library - Edition "aletheia") - 2.11.0
  * proving-kerberos (Team33 Proving Library - Edition "kerberos") - 2.7.0
  * records-metis (Team33 Records Library - Edition "metis") - 2.10.2
  * records-triton (Team33 Records Library - Edition "triton") - 2.13.0
  * reflect-luna (Team33 Reflection Library - Edition "luna") - 2.7.2
  * reflect-pandora (Team33 Reflection Library - Edition "pandora") - 2.7.2
  * streamable-galatea (Team33 Streamable Library - Edition "galatea") - 2.13.0
  * typing-proteus (Team33 Typing Library - Edition "proteus") - 2.11.0
  * value-sinope (Team33 Value Library - Edition "sinope") - 2.9.0

### Deprecated

* (patterns-lib - previous releases)
  * decision-carpo (Team33 Decision Library - Edition "carpo") - 2.8.2
  * decision-leda (Team33 Decision Library - Edition "leda") - 1.26.0
  * decision-telesto (Team33 Decision Library - Edition "telesto") - 1.26.0
  * hierarchy-mab (Team33 Hierarchy Library - Edition "mab") - 2.8.0
  * io-adrastea (Team33 IO Library - Edition "adrastea") - 2.8.0
  * io-deimos (Team33 IO Library - Edition "deimos") - 2.8.0
  * io-phobos (Team33 IO Library - Edition "phobos") - 2.8.0
  * lazy-narvi (Team33 Lazy Initialization Library - Edition "narvi") - 2.9.0
  * notes-eris (Team33 Notifications Library - Edition "eris") - 2.8.2
  * random-mimas (Team33 Randomization Library - Edition "mimas") - 1.13.0
  * random-tarvos (Team33 Randomization Library - Edition "tarvos") - 1.19.0
  * serial-charon (Team33 Serial Collection Library - Edition "charon") - 1.27.0
  * streamable-naiad (Team33 Streamable Library - Edition "naiad") - 2.10.2
  * tuple-janus (Team33 Tuple Library - Edition "janus") - 2.8.2

### Annex - not deployed, not featured

* patterns-annex (Team33 Patterns Annex)
  * pinned-testing (Tests for pinned modules)

## TODO

### next

* ☐ Pinned module json-charon to 2.13.1 (still featured)

### further

* ☐ Separate package ...cursor.iris from module json-charon
* ☐ Module arbitrary-mimas:
  * ☐ Removed deprecated items
* ☐ Module streamable-galatea:
  * ☐ Removed deprecated items
* ☐ Module collection-mneme:
  * ☐ Removed deprecated items
* ☐ Module records-triton:
  * ☐ Removed deprecated items
  * ☐ Support for 'listable' types
  * ☐ Support for 'mappable' types

## Change Log

### 2.14.0-SNAPSHOT

### 2.13.1

* Pinned module streamable-galatea to 2.13.0 (still featured)
* Pinned module collection-mneme to 2.13.0 (still featured)
* Pinned module records-triton to 2.13.0 (still featured)
* Module json-charon:
  * Introduced a Cursor (package ...cursor.iris)
  * Added support for UTF16 character sequences ("\uXXXX")
  * Improved reporting of invalid states.
  * Fixed several flaws and bugs
* Drafts:
  * Added module json-triton

### 2.13.0

* Added module json-charon
* Unpinned module records-triton:
  * Applied module json-charon
* Unpinned module streamable-galatea:
  * Added some factory methods *.by(*)
  * Marked some factory methods *.of(*) as deprecated
* Module collection-mneme:
  * Added some factory methods *.by(*)
  * Marked some factory methods *.of(*) as deprecated
* Drafts:
  * Removed module json-charon

### 2.12.1

* Pinned module config-eunomia to 2.12.0 (still featured)
* Unpinned module collection-mneme
  * fixed ImmutableList: equals() and hashCode()
  * refined FinalList.of(Collection), FinalSet.of(Collection), FinalMap.of(Map)
* Drafts:
  * Added module json-charon
  * Removed module json-jota

### 2.12.0

* Added module config-eunomia
* Pinned module predicates-aletheia to 2.11.0 (still featured)
* Pinned module typing-proteus to 2.11.0 (still featured)
* Pinned module arbitrary-mimas to 2.11.0 (still featured)
* Drafts:
  * Removed module zz-config-eunomia
  * Created parent module patterns-drafts
  * Moved draft modules from patterns-lib to patterns-drafts
  * Renamed draft modules zz-* -> *

### 2.11.0

* Pinned module collection-mneme to 2.10.4 (still featured)
* Unpinned module typing-proteus
  * Updated dependencies
  * Added method Type.isAssignableFrom (Type)
* Unpinned module arbitrary-mimas
  * Added class Generator.Basic
  * Added method Generator.anyDataset(Map)
  * Marked as deprecated:
    * Charger
    * Initiator
    * UnfitConditionException
* Added module predicates-aletheia
* Drafts:
  * Removed module zz-arbitrary-mimas
  * Module zz-conzept-alpha
    * Removed package functions.alpha
  * Added module zz-beans-hermes

### 2.10.4

* Module collection-mneme
  * Refined ImmutableXYZ.proxy (_xyz_):
    * Avoid proxy instantiation if _xyz_ is already an ImmutableXYZ
* Drafts:
  * Added module zz-arbitrary-mimas
  * Added module zz-arbitrary-tyche

### 2.10.3

* Pinned module building-elara to 2.10.2 (still featured)
* Pinned module records-metis to 2.10.2 (still featured)
* Pinned module records-triton to 2.10.2 (still featured)
* Pinned module streamable-galatea to 2.10.2 (still featured)
* Pinned module streamable-naiad to 2.10.2 (deprecated)
* Module collection-mneme
  * Added class ImmutableIterator
  * Added class ImmutableListIterator
  * Added class ImmutableCollection
  * Added class ImmutableSet
  * Added class ImmutableList
  * Added class ImmutableEntry
  * Added class ImmutableMap
  * FinalSet extends ImmutableSet
  * FinalList extends ImmutableList
  * FinalEntry extends ImmutableEntry
  * FinalMap extends ImmutableMap

### 2.10.2

* Pinned module files-pluto to 2.10.1 (still featured)
* Pinned module files-styx to 2.10.1 (still featured)
* Pinned module io-thalassa to 2.10.1 (still featured)
* Pinned module io-thalassa-base to 2.10.1 (still featured)
* Pinned module io-thalassa-records to 2.10.1 (still featured)
* Pinned module typing-proteus to 2.10.1 (still featured)
* Unpinned module streamable-galatea
  * Rehabilitated module from 2.8.1
  * Refined interface Streamable
  * Added class Buffer
  * Marked interface Streamer as deprecated
  * Some further refinements
* Unpinned module streamable-naiad
  * Marked as deprecated
* Unpinned module collection-mneme
  * Added method FinalList.collector()
  * Added method FinalSet.collector()
  * Added method FinalMap.collector()
  * Some further refinements
* Module building-elara
  * Refined dependencies
* Module records-metis
  * Updated usage of FinalMap
* Module records-triton
  * Refined dependencies
* Drafts:
  * Added module zz-config-eunomia

### 2.10.1

* Module records-metis:
  * Refined dependencies
* Module records-triton:
  * Refined dependencies
* Module typing-proteus:
  * Refined Javadoc
* Unpinned module building-elara:
  * Added method Setup.forEach (Stream)
  * Marked as deprecated:
    * Dependency: streamable-galatea
    * Method Setup.forEach (Streamable, BiFunction)
* Unpinned module files-styx:
  * Updated dependencies
* Unpinned module files-pluto:
  * Updated dependencies
* Unpinned module io-thalassa, split into:
  * Module io-thalassa-base:
    * Provides everything except RecordIO
    * Refined dependencies
  * Module io-thalassa-records:
    * Depends on io-thalassa-base
    * Depends on records-triton
    * Provides RecordIO
      * ☐ Added support for generic record types
  * Module io-thalassa:
    * Depends on io-thalassa-base
    * Depends on io-thalassa-records
* Pinned module streamable-galatea to 2.10.0 (deprecated)
* Pinned module collection-mneme to 2.10.0 (still featured)
* Pinned module streamable-naiad to 2.10.0 (still featured)

### 2.10.0

* Pinned module lazy-narvi to 2.9.0 (deprecated)
* Pinned module lazy-janus to 2.9.0 (still featured)
* Pinned module value-sinope to 2.9.0 (still featured)
* Added module streamable-naiad
* Unpinned module streamable-galatea:
  * Marked as deprecated
* Added module collection-mneme
* Added module typing-proteus
* Added module records-metis
* Module records-triton:
  * Added support for generic record types
  * Applied module records-metis
  * Refined tests
  * Marked as deprecated:
    * Descriptor
    * Triton.descriptor (Class)
    * Triton.toMap (Record)
    * Triton.toRecord (Class,Map)
* Drafts:
  * Removed module zz-records-rho
  * Removed module zz-typing-proteus
  * Removed module zz-records-triton
  * Added module zz-json-jota

### 2.9.0

* Added module value-sinope
* Added module lazy-janus
* Unpinned module lazy-narvi:
  * Marked as deprecated
* Module records-triton:
  * Updated dependencies
* Drafts:
  * Removed module zz-lazy-lambda
  * Removed module zz-typing-theta
  * Moved module concept-alpha -> zz-conzept-alpha
  * Added module zz-typing-proteus
  * Added module zz-records-triton
    * Some refinements vs. records-triton
    * Applies zz-typing-proteus
    * Enhanced tests
  * Added module zz-records-rho
    * Basic support for 'listable' types

### 2.8.3

* Module concept-alpha:
  * Added escaping.namaka
  * Added tree.styx
* Drafts:
  * Added module zz-lazy-lambda
  * Added module zz-math-my
  * Added module zz-typing-theta
* Pinned module decision-carpo to 2.8.2 (deprecated)
* Pinned module notes-eris to 2.8.2 (deprecated)
* Pinned module tuple-janus to 2.8.2 (deprecated)
* Pinned module files-pluto to 2.8.2 (still featured)
* Pinned module files-styx to 2.8.2 (still featured)
* Pinned module io-thalassa to 2.8.2 (still featured)
* Module pinned-testing:
  * Added tests for pinned modules

### 2.8.2

* Module records-triton: Support for 'stringable' types
* Module files-styx: refined package-info
* Pinned module arbitrary-mimas to 2.8.1 (still featured)
* Pinned module decision-thyone to 2.8.1 (still featured)
* Pinned module enums-pan to 2.8.1 (still featured)
* Pinned module exceptional-dione to 2.8.1 (still featured)
* Pinned module lazy-narvi to 2.8.1 (still featured)
* Pinned module streamable-galatea to 2.8.1 (still featured)
* Unpinned deprecated module decision-carpo to rebuild
  * (something seams wrong with 2.6.1)
* Unpinned module notes-eris and marked as deprecated
* Unpinned module tuple-janus and marked as deprecated

### 2.8.1

* Pinned module io-deimos to 2.8.0 (deprecated)
* Pinned module io-adrastea to 2.8.0 (deprecated)
* Pinned module hierarchy-mab to 2.8.0 (deprecated)
* Pinned module io-phobos to 2.8.0 (deprecated)
* Pinned module building-anthe to 2.8.0 (still featured)
* Pinned module building-elara to 2.8.0 (still featured)
* Pinned module collection-ceres to 2.8.0 (still featured)
* Module records-triton: added Options to JSON rendering
* Module files-styx:
  * Fixed basic ordering (IGNORE_CASE, RESPECT_CASE)
  * Added/refined javadoc

### 2.8.0

* Marked module io-deimos as deprecated
* Marked module io-adrastea as deprecated (refined)
* Marked module hierarchy-mab as deprecated (refined)
* Unpinned module io-phobos and marked as deprecated
* Pinned module hashing-pandia to 2.7.2 (still featured)
* Pinned module expiry-tethys to 2.7.2 (still featured)
* Pinned module reflect-luna to 2.7.2 (still featured)
* Pinned module reflect-pandora to 2.7.2 (still featured)

### 2.7.2

* Added module files-pluto
* Added module files-styx
* Marked module io-adrastea as deprecated
* Marked module hierarchy-mab as deprecated
* Refined module io-deimos ...
  * refined dependencies
  * fixed Javadoc

### 2.7.1

* Added module io-thalassa
* Refined module io-deimos ...
  * Marked class TextIO as deprecated
* Pinned module execution-metis to 2.7.0 (still featured)
* Pinned module matching-rhea to 2.7.0 (still featured)
* Pinned module pooling-ariel to 2.7.0 (still featured)
* Pinned module proving-kerberos to 2.7.0 (still featured)

### 2.7.0

* Added module records-triton
* Pinned module decision-carpo to 2.6.1 (deprecated)

### 2.6.1

* Pinned module serial-charon to 1.27.0 (deprecated)
* Unpinned module decision-carpo
  * Marked module as deprecated

### 2.6.0

* Added module hierarchy-mab
* Added module io-adrastea
* Refined module decision-thyone ...
  * added methods Choices.applying (*)

### 2.5.0

* Added module decision-thyone
* Pinned module decision-carpo to 2.4.1 (still featured)

### 2.4.1

* Pinned module decision-leda to 1.26.0 (deprecated)
* Pinned module decision-telesto to 1.26.0 (deprecated)

### 2.4.0

* Added module proving-kerberos

### 2.3.0

* Added module streamable-galatea
* Refined module building-elara ...
  * added method Setup.forEach (...)
  * removed deprecated class BuilderBase

### 2.2.0

* Added module building-anthe
* Refined module building-elara ...
  * Marked class BuilderBase as deprecated

### 2.1.3

* Refined module lazy-narvi ...
  * removed deprecated items
  * ReLazy & XReLazy: refactored reset () to avoid unnecessary activity
* Refined module expiry-tethys ...
  * refactored implementation
  * thoroughly refactored tests to reduce fragility
* Some more slight refinements

### 2.1.2

* Using de.team33:mvn-config-alpha:2.0.0 as super parent pom
* Refined module decision-carpo ...
  * fixed: Cases may reply _null_

### 2.1.1

* Refined module lazy-narvy ...
  * Added method peek () to class LazyFeatures
  * Added javadoc to class LazyFeatures

### 2.1.0

* Unpinned and refined module collection-ceres
  * Added method Collecting.retain (Collection, Object)
  * Added method Collecting.retain (Collection, Object, Object, ...)
  * Added method Collecting.Setup.retain (Object)
  * Added method Collecting.Setup.retain (Object, Object, ...)

### 2.0.3

* Set java language level to 17
* Removed some deprecated items
* Several refinements
* Refined module lazy-narvy ...
  * Added class ReLazy
  * Added class XReLazy
  * Added class InitException
  * Marked class Lazy.InitException as deprecated
* Pinned module io-phobos to 1.25.0
* Pinned module notes-eris to 1.25.0
* Pinned module collection-ceres to 1.25.0

### 1.25.0

* Added module matching-rhea

### 1.24.1

* Pinned module serial-charon to 1.24.0
* Pinned module tuple-janus to 1.24.0

### 1.24.0

* Pinned module decision-leda to 1.23.0
* Added module decision-carpo

### 1.23.0

* Pinned module decision-telesto to 1.22.0
* Added module decision-leda

### 1.22.0

* Added module hashing-pandia

### 1.21.1

* Refined module enums-pan ...
  * Added method Values.mapAll (Predicate, Function)
  * Refined javadoc
* Refined module exceptional-dione ...
  * Added class Ignoring
  * Refined testing

### 1.21.0

* Refined module enums-pan ...
  * Added class Values
  * Marked class EnumValues as deprecated
* Refactored module io-phobos

### 1.20.0

* Added module enums-pan

### 1.19.3

* Pinned deprecated module testing-titan to 1.19.2

### 1.19.2

* Marked module testing-titan as deprecated

### 1.19.1

* Refined module arbitrary-mimas
* Pinned deprecated module random-tarvos to 1.19.0

### 1.19.0

* Added module arbitrary-mimas
* Marked module random-tarvos as deprecated

### 1.18.3

* Refined module io-deimos ...
  * Added class Resource
  * Marked TextIO.read (InputStream) as deprecated

### 1.18.1

* building-elara
  * Refined existing classes
  * Added class DataBuilder

### 1.18.0

* Added module collection-ceres
* Removed some deprecated methods from non-deprecated classes
  * de.team33.patterns.building.elara.Charger.release ()
  * de.team33.patterns.exceptional.dione.Revision.finish ()
  * de.team33.patterns.exceptional.dione.Revision.finish (Function)

### 1.17.0

* Added module decision-telesto
* Added module io-phobos

### 1.16.0

* Added module reflect-pandora

### 1.15.0

* Added module io-deimos ...
  * Added class TextIO
* Refined module testing-titan ...
  * Marked class TextIO as deprecated

### 1.14.2

* Refined module testing-titan ...
  * Added class FileIO
  * Added class ZipIO
  * Added class TextIO
  * Added class FileInfo
* Refined module expiry-tethys ...
  * Added class XRecent
* Refined module pooling-ariel ...
  * Added class XRProvider

### 1.14.1

* Added class Redirected to module testing-titan

### 1.14.0

* Added module serial-charon

### 1.13.2

* Pinned deprecated module exceptional-01 to 1.13.1
* Prepared site url for multiple major releases

### 1.13.1

* Pinned deprecated module exceptional-01 to 1.13.0
* Pinned deprecated module production-01 to 1.13.0
* Pinned deprecated module random-mimas to 1.13.0
* Pinned deprecated module lazy-01 to 1.13.0
* Pinned deprecated module properties-01 to 1.13.0
* Added module pooling-ariel
  * Marked module pooling-01 as deprecated

### 1.13.0

* Marked module properties-01 as deprecated
* Marked module production-01 as deprecated
* Pinned deprecated module random-01 to 1.12.2
* Pinned deprecated module testing-01 to 1.12.2
* Added module exceptional-dione
  * Marked module exceptional-01 as deprecated
* Refined module random-tarvos ...
  * added simple factory methods to Generator

### 1.12.2

* Added class RProvider to module pooling-01
* Refined module expiry-tethys
* Refined module reflect-luna ...
  * Added option <public fields> to class Fields
  * Fields ignorable by name

### 1.12.0

* Added module notes-eris
* Added module execution-metis

### 1.11.1

* reflect-luna ...
  * de.team33.patterns.reflect.luna.Fields
    * added method stream ()
    * added method toMap ()
    * refined samples

### 1.11.0

* Refactored project structure

### 1.10.1

* building-elara
  * Refined existing classes
  * Added several classes and functionality

### 1.10.0

* Added module building-elara

