# Architecture

```text
Fabric client
  ├─ FULL entrypoint ─────┐
  └─ VISUALS entrypoint ─┤
                          v
                    ClientBootstrap
                          |
                    ModuleCatalog
                          |
                    ModuleRegistry
                          |
                    ModuleRuntime
                     /        \
              ModuleScreen   Feature adapters
                   |              |
             persistent state   reversible client hooks
```

The shared runtime enforces edition availability before a module can be toggled. Each edition stores its own settings under `config/ultimate-larp/full` or `config/ultimate-larp/visuals`. The Right Shift key opens the in-game module browser.

The module catalogue remains a specification index. A module is not considered implemented merely because it is present in the registry. Feature adapters are added independently and should restore any client setting they temporarily modify. Nova and Bunny entries remain shared across both editions; the client-expansion entries remain FULL-only.
