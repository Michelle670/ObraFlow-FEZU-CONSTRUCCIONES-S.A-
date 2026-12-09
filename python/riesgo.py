"""Demo reproducible. Datos SINTÉTICOS, no evidencia de rendimiento en producción.
El conjunto reservado se evalúa una sola vez después de elegir con validación.
El artefacto guarda los nodos del DecisionTreeClassifier y sus clases.
"""
import sys, json, random, math
NAMES = ["Duracion prevista", "Dias restantes", "Avance porcentual", "Material disponible", "Personal disponible", "Dependencias pendientes", "Impedimento abierto"]
def train(data):
    import sklearn
    from sklearn.tree import DecisionTreeClassifier
    from sklearn.metrics import precision_score, recall_score, f1_score, confusion_matrix
    rng=random.Random(2026)
    # Cada fila representa una tarea distinta; orden temporal simulado creciente.
    X=[]; y=[]
    for i in range(500):
        duration=rng.randint(4,60); remaining=rng.randint(0,duration-1)
        progress=rng.randint(0,100); material=rng.randint(0,1); staff=rng.randint(0,5)
        deps=rng.randint(0,2); impediment=rng.randint(0,1)
        # Fin real simulado, posterior a la captura. No se incorpora como característica.
        required=max(0,math.ceil((100-progress)/100*duration*(1.2 if staff<2 else .55)))
        finish=required+(0 if material else 9)+deps*3+impediment*8+rng.randint(-2,2)
        X.append([duration,remaining,progress,material,staff,deps,impediment]); y.append(int(finish>remaining))
    a,b=350,400
    for part in (y[:a],y[a:b],y[b:]):
        if len(set(part))!=2: raise ValueError('Particion monoclase')
    scores=[]; models=[]
    for depth,leaf in [(3,5),(5,4),(8,3)]:
        model=DecisionTreeClassifier(criterion='gini',max_depth=depth,min_samples_leaf=leaf,random_state=2026)
        model.fit(X[:a],y[:a]); pred=model.predict(X[a:b]); models.append(model)
        scores.append(dict(depth=depth,leaf=leaf,validation_f1=float(f1_score(y[a:b],pred,zero_division=0))))
    model=models[max(range(3),key=lambda i:scores[i]['validation_f1'])]
    pred=model.predict(X[b:]); baseline=[int((v[0]-v[1])/v[0]>=.5 and v[2]<50) for v in X[b:]]
    t=model.tree_
    return dict(dataset='DEMO-SINTETICO-2026-v1',oficio=data['oficio'],sklearn=sklearn.__version__,seed=2026,train=350,validation=50,test=100,configurations=scores,
        f1=float(f1_score(y[b:],pred,zero_division=0)),baselineF1=float(f1_score(y[b:],baseline,zero_division=0)),precision=float(precision_score(y[b:],pred,zero_division=0)),recall=float(recall_score(y[b:],pred,zero_division=0)),confusion=confusion_matrix(y[b:],pred,labels=[0,1]).tolist(),baselineConfusion=confusion_matrix(y[b:],baseline,labels=[0,1]).tolist(),
        tree=dict(left=t.children_left.tolist(),right=t.children_right.tolist(),feature=t.feature.tolist(),threshold=t.threshold.tolist(),value=t.value.tolist(),classes=model.classes_.tolist()))
def predict(data):
    tree=data['model']['tree']; x=data['x']; node=0; path=[]
    if len(x)!=7: raise ValueError('Caracteristicas invalidas')
    while tree['left'][node]!=tree['right'][node]:
        f=tree['feature'][node]; cut=tree['threshold'][node]; left=x[f]<=cut
        path.append(f'{NAMES[f]}: {x[f]} {"<=" if left else ">"} {cut:.2f}')
        node=tree['left'][node] if left else tree['right'][node]
    values=tree['value'][node][0]; label=tree['classes'][max(range(len(values)),key=lambda i:values[i])]
    return dict(label=int(label),explanation='; '.join(path) or 'Hoja inicial del arbol')
if __name__=='__main__':
    data=json.load(sys.stdin)
    result=train(data) if sys.argv[1]=='train' else predict(data) if sys.argv[1]=='predict' else None
    if result is None: raise ValueError('Modo invalido')
    print(json.dumps(result,ensure_ascii=True,allow_nan=False,separators=(',',':')))
