/**
 * Hand-written data structures used by CargoHub (course Step 2).
 *
 * <h2>What is in this package</h2>
 * <ul>
 *   <li><b>Static arrays (2)</b>
 *       {@link cargohub.ds.StaticRateTable} - fixed 2D rate grid;
 *       {@link cargohub.ds.StaticStatusBoard} - fixed counter per shipment status.</li>
 *   <li><b>Dynamic arrays (2)</b>
 *       {@link cargohub.ds.DynamicArray} - growable object array;
 *       {@link cargohub.ds.IntHistory} - growable primitive int array.</li>
 *   <li><b>Stacks (2)</b>
 *       {@link cargohub.ds.ManifestStack} - container unloading (last in, first out);
 *       {@link cargohub.ds.UndoStack} - undo history (newest action first).
 *       Both extend {@link cargohub.ds.CargoStack}.</li>
 *   <li><b>Queues (2)</b>
 *       {@link cargohub.ds.SupportQueue} - support tickets answered in arrival order;
 *       {@link cargohub.ds.CustomsQueue} - customs clearance in arrival order.
 *       Both extend {@link cargohub.ds.CargoQueue}.</li>
 *   <li><b>Deques (2)</b>
 *       {@link cargohub.ds.RouteDeque} - route stops changed at both ends;
 *       {@link cargohub.ds.NotificationDeque} - bounded newest-first notifications.
 *       Both use {@link cargohub.ds.CargoDeque}.</li>
 * </ul>
 *
 * <h2>Why these structures fit the scenarios</h2>
 * <p>A stack is LIFO, which matches a one-door container and an undo history.
 * A queue is FIFO, which matches a support line and a customs line where the
 * oldest arrival must be served first. A deque allows edits at both ends,
 * which matches a delivery route that can gain an urgent stop at the front or
 * lose its last stop, and a notification feed that adds at the front while
 * dropping the oldest at the back.</p>
 *
 * <h2>Complexity improvements implemented in the project</h2>
 * <ol>
 *   <li><b>Time 1</b> - {@code UserRepository.findByEmail} was a linear scan
 *       (O(n)); it now uses an email-to-user HashMap (O(1) average).</li>
 *   <li><b>Time 2</b> - {@code StaticRateTable.rate()} would otherwise find the
 *       mode and zone by walking the name arrays (O(m + z) per call); the class
 *       builds name-to-index maps once, so a rate lookup is O(1) average.
 *       {@link cargohub.ds.StaticStatusBoard} uses the same technique for its
 *       status counters.</li>
 *   <li><b>Space 1</b> - repository read paths copied the whole list with
 *       {@code findAll()} (O(n) extra); {@code AbstractInMemoryRepository.viewAll()}
 *       returns a read-only view that costs O(1) extra.</li>
 *   <li><b>Space 2</b> - saving built a full {@code List<String>} before writing
 *       (O(n) extra); {@code FileStore.writeEach()} streams one line at a time
 *       (O(1) extra). The client table also switched from building every row
 *       (O(rows * cols)) to a streaming {@code TablePrinter.TableSource}
 *       (O(cols) extra).</li>
 * </ol>
 *
 * <p>Each class carries its own time and space complexity notes at the end of
 * the file.</p>
 */
package cargohub.ds;
