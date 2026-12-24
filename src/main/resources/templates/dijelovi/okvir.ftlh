<#-- Zajednički dijelovi stranica. Upotreba: <#import "../dijelovi/okvir.ftlh" as o> -->

<#-- Okvir svake stranice: zaglavlje, meni, poruka o uspjehu i podnožje.
     Stranica s vlastitom klasom (npr. prijava) sama raspoređuje poruku i nema podnožje. -->
<#macro stranica naslov klasa="">
<!doctype html>
<html lang="bs">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>${naslov} | eStipendija Vitez</title>
  <link rel="icon" href="/img/logo.png">
  <link rel="stylesheet" href="/css/stil.css">
  <script src="/js/tema.js"></script>
  <script src="/js/potvrda.js" defer></script>
</head>
<body class="<#if klasa?has_content>${klasa}<#else>${korisnik???then('sa-menijem', 'bez-menija')}</#if>">
<#if korisnik??><@meni/></#if>
<main>
<#if poruka?? && !klasa?has_content><p class="obavijest uspjeh" role="status">${poruka}</p></#if>
<#nested>
<#if !klasa?has_content><footer>eStipendija Vitez, web v${verzija!}</footer></#if>
</main>
</body>
</html>
</#macro>

<#-- Glavni meni. Treća vrijednost su uloge koje vide stavku. -->
<#macro meni>
<#local stavke = [
  ["/konkursi", "Konkursi", "ADMIN KOMISIJA STUDENT"],
  ["/prijave", "Prijave", "ADMIN KOMISIJA STUDENT"],
  ["/korisnici", "Korisnici", "ADMIN"],
  ["/profil", "Moj profil", "STUDENT"]
]>
<nav class="meni" aria-label="Glavni meni">
  <a class="brend" href="/"><img src="/img/logo.png" alt="" width="36" height="36"> eStipendija Vitez</a>
  <ul>
    <#list stavke as s><#if s[2]?contains(korisnik.uloga.name())>
      <li><a href="${s[0]}"<#if (putanja!"")?starts_with(s[0])> aria-current="page"</#if>>${s[1]}</a></li>
    </#if></#list>
  </ul>
  <div class="racun">
    <strong>${korisnik.punoIme}</strong>
    <span>${korisnik.uloga.naziv}</span>
    <button type="button" class="dugme-meni" data-promijeni-temu>Tamna tema</button>
    <form method="post" action="/prijava?_method=DELETE"><button class="dugme-meni">Odjavi se</button></form>
  </div>
</nav>
</#macro>

<#-- Poruka o neispravnom unosu iznad forme. -->
<#macro greskaForme><#if greska??><p class="obavijest greska" role="alert">${greska}</p></#if></#macro>

<#-- Stavke padajuće liste iz enuma. -->
<#macro opcije lista izabrano="">
  <#list lista as x><option value="${x.name()}"<#if x.name() == izabrano> selected</#if>>${x.naziv}</option></#list>
</#macro>

<#-- Oznaka statusa u boji. -->
<#macro status s><span class="status ${s.name()?lower_case}">${s.naziv}</span></#macro>

<#-- Dugme koje šalje DELETE uz potvrdu. -->
<#macro obrisi adresa pitanje tekst="Obriši" klasa="malo">
<form method="post" action="${adresa}?_method=DELETE" data-potvrda="${pitanje}"><button class="dugme ${klasa} opasno">${tekst}</button></form>
</#macro>
